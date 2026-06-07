package com.generated.ldlibseat.service;

import com.generated.ldlibseat.exception.ApiException;
import com.generated.ldlibseat.model.dto.CreateReservationRequest;
import com.generated.ldlibseat.model.dto.ReservationResponse;
import com.generated.ldlibseat.model.entity.Reservation;
import com.generated.ldlibseat.model.entity.Seat;
import com.generated.ldlibseat.model.enums.ReservationStatus;
import com.generated.ldlibseat.repository.ReservationRepository;
import com.generated.ldlibseat.repository.SeatRepository;
import com.generated.ldlibseat.security.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ReservationService {

  private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

  private final ReservationRepository reservationRepository;
  private final SeatRepository seatRepository;
  private final UserPreferenceService userPreferenceService;

  @Autowired
  public ReservationService(
    ReservationRepository reservationRepository,
    SeatRepository seatRepository,
    UserPreferenceService userPreferenceService
  ) {
    this.reservationRepository = reservationRepository;
    this.seatRepository = seatRepository;
    this.userPreferenceService = userPreferenceService;
  }

  @Transactional
  public ReservationResponse createReservation(CreateReservationRequest request) {
    Long userId = CurrentUser.requireUserId();

    Seat seat = seatRepository.findById(request.seatId())
      .orElseThrow(() -> new ApiException("座位不存在", 404));

    LocalDate today = LocalDate.now();
    if (request.reserveDate().isBefore(today)) {
      throw new ApiException("不能预约过去的日期", 400);
    }

    if (request.startTime().isAfter(request.endTime())) {
      throw new ApiException("开始时间不能晚于结束时间", 400);
    }

    List<Reservation> conflicts = reservationRepository.findConflictingReservations(
      request.seatId(),
      request.reserveDate(),
      request.startTime(),
      request.endTime()
    );

    if (!conflicts.isEmpty()) {
      throw new ApiException("该时段座位已被预约", 409);
    }

    Reservation reservation = new Reservation();
    reservation.setUserId(userId);
    reservation.setSeatId(request.seatId());
    reservation.setReserveDate(request.reserveDate());
    reservation.setStartTime(request.startTime());
    reservation.setEndTime(request.endTime());
    reservation.setStatus(ReservationStatus.RESERVED);
    reservation.setQrCode(UUID.randomUUID().toString());

    reservation = reservationRepository.save(reservation);
    log.info("用户 {} 成功预约座位 {}，时段: {} {} - {}",
      userId, seat.getSeatCode(), request.reserveDate(),
      request.startTime(), request.endTime());

    userPreferenceService.recalculateAfterReservation(userId);

    return toResponse(reservation, seat);
  }

  @Transactional(readOnly = true)
  public List<ReservationResponse> getMyReservations() {
    Long userId = CurrentUser.requireUserId();
    List<Reservation> reservations = reservationRepository.findByUserIdOrderByCreatedAtDesc(userId);

    List<Long> seatIds = reservations.stream()
      .map(Reservation::getSeatId)
      .distinct()
      .toList();

    var seatMap = seatRepository.findAllById(seatIds).stream()
      .collect(java.util.stream.Collectors.toMap(Seat::getId, s -> s));

    return reservations.stream()
      .map(r -> toResponse(r, seatMap.get(r.getSeatId())))
      .toList();
  }

  @Transactional
  public ReservationResponse cancelReservation(Long id) {
    Long userId = CurrentUser.requireUserId();
    Reservation reservation = reservationRepository.findById(id)
      .orElseThrow(() -> new ApiException("预约不存在", 404));

    if (!reservation.getUserId().equals(userId)) {
      throw new ApiException("无权取消他人预约", 403);
    }

    if (reservation.getStatus() != ReservationStatus.RESERVED) {
      throw new ApiException("当前状态无法取消", 400);
    }

    reservation.setStatus(ReservationStatus.CANCELLED);
    reservation = reservationRepository.save(reservation);

    log.info("用户 {} 取消了预约 {}", userId, id);

    Seat seat = seatRepository.getReferenceById(reservation.getSeatId());
    return toResponse(reservation, seat);
  }

  @Transactional
  public ReservationResponse checkIn(Long id) {
    Long userId = CurrentUser.requireUserId();
    Reservation reservation = reservationRepository.findById(id)
      .orElseThrow(() -> new ApiException("预约不存在", 404));

    if (!reservation.getUserId().equals(userId)) {
      throw new ApiException("无权操作他人预约", 403);
    }

    if (reservation.getStatus() != ReservationStatus.RESERVED) {
      throw new ApiException("当前状态无法签到", 400);
    }

    reservation.setStatus(ReservationStatus.CHECKED_IN);
    reservation.setCheckInTime(LocalDateTime.now());
    reservation = reservationRepository.save(reservation);

    log.info("用户 {} 签到成功，预约 {}", userId, id);

    Seat seat = seatRepository.getReferenceById(reservation.getSeatId());
    return toResponse(reservation, seat);
  }

  @Transactional
  public ReservationResponse checkOut(Long id) {
    Long userId = CurrentUser.requireUserId();
    Reservation reservation = reservationRepository.findById(id)
      .orElseThrow(() -> new ApiException("预约不存在", 404));

    if (!reservation.getUserId().equals(userId)) {
      throw new ApiException("无权操作他人预约", 403);
    }

    if (reservation.getStatus() != ReservationStatus.CHECKED_IN) {
      throw new ApiException("当前状态无法签退", 400);
    }

    reservation.setStatus(ReservationStatus.COMPLETED);
    reservation.setCheckOutTime(LocalDateTime.now());
    reservation = reservationRepository.save(reservation);

    log.info("用户 {} 签退成功，预约 {}", userId, id);

    userPreferenceService.recalculateAfterReservation(userId);

    Seat seat = seatRepository.getReferenceById(reservation.getSeatId());
    return toResponse(reservation, seat);
  }

  private ReservationResponse toResponse(Reservation reservation, Seat seat) {
    return new ReservationResponse(
      reservation.getId(),
      reservation.getUserId(),
      reservation.getSeatId(),
      seat != null ? seat.getSeatCode() : null,
      seat != null ? seat.getFloor() : null,
      seat != null ? seat.getAreaZone() : null,
      seat != null ? seat.getSeatType().name() : null,
      reservation.getReserveDate(),
      reservation.getStartTime(),
      reservation.getEndTime(),
      reservation.getStatus().name(),
      reservation.getQrCode()
    );
  }
}
