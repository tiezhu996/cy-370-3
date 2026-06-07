package com.generated.ldlibseat.service;

import com.generated.ldlibseat.exception.ApiException;
import com.generated.ldlibseat.model.dto.SeatResponse;
import com.generated.ldlibseat.model.dto.UserPreferenceResponse;
import com.generated.ldlibseat.model.entity.Seat;
import com.generated.ldlibseat.repository.SeatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SeatService {

  private static final Logger log = LoggerFactory.getLogger(SeatService.class);

  private final SeatRepository seatRepository;
  private final UserPreferenceService userPreferenceService;

  @Autowired
  public SeatService(
    SeatRepository seatRepository,
    UserPreferenceService userPreferenceService
  ) {
    this.seatRepository = seatRepository;
    this.userPreferenceService = userPreferenceService;
  }

  @Transactional(readOnly = true)
  public List<Integer> getAllFloors() {
    return seatRepository.findAllFloors();
  }

  @Transactional(readOnly = true)
  public List<String> getAreasByFloor(Integer floor) {
    return seatRepository.findAreasByFloor(floor);
  }

  @Transactional(readOnly = true)
  public List<SeatResponse> getSeatsByFloor(Integer floor, boolean applyPreference) {
    log.info("查询 {} 楼座位，应用偏好: {}", floor, applyPreference);

    List<Seat> seats = seatRepository.findByFloor(floor);
    UserPreferenceResponse preference = null;

    if (applyPreference) {
      Long userId = com.generated.ldlibseat.security.CurrentUser.getUserId();
      if (userId != null) {
        preference = userPreferenceService.getUserPreference(userId);
      }
    }

    List<SeatResponse> responses = seats.stream()
      .map(seat -> toResponse(seat, preference))
      .sorted(Comparator.comparing((SeatResponse s) -> !Boolean.TRUE.equals(s.isPreferred()))
        .thenComparing(SeatResponse::seatCode))
      .toList();

    log.info("返回 {} 个座位，其中 {} 个为偏好座位",
      responses.size(),
      responses.stream().filter(r -> Boolean.TRUE.equals(r.isPreferred())).count());

    return responses;
  }

  @Transactional(readOnly = true)
  public Seat getSeatById(Long id) {
    return seatRepository.findById(id)
      .orElseThrow(() -> new ApiException("座位不存在", 404));
  }

  @Transactional(readOnly = true)
  public SeatResponse getSeatResponseById(Long id, boolean applyPreference) {
    Seat seat = getSeatById(id);
    UserPreferenceResponse preference = null;

    if (applyPreference) {
      Long userId = com.generated.ldlibseat.security.CurrentUser.getUserId();
      if (userId != null) {
        preference = userPreferenceService.getUserPreference(userId);
      }
    }

    return toResponse(seat, preference);
  }

  @Transactional(readOnly = true)
  public Integer getRecommendedFloor() {
    Long userId = com.generated.ldlibseat.security.CurrentUser.getUserId();
    if (userId == null) {
      return getAllFloors().stream().findFirst().orElse(1);
    }

    UserPreferenceResponse preference = userPreferenceService.getUserPreference(userId);
    if (preference.preferredFloor() != null) {
      return preference.preferredFloor();
    }

    return getAllFloors().stream().findFirst().orElse(1);
  }

  private SeatResponse toResponse(Seat seat, UserPreferenceResponse preference) {
    boolean isPreferred = preference != null
      && userPreferenceService.isPreferredSeat(seat, preference);
    String matchReason = preference != null
      ? userPreferenceService.calculateMatchReason(seat, preference)
      : null;

    return new SeatResponse(
      seat.getId(),
      seat.getSeatCode(),
      seat.getFloor(),
      seat.getAreaZone(),
      seat.getSeatType().name(),
      seat.getHasWindow(),
      seat.getHasPower(),
      seat.getPositionX(),
      seat.getPositionY(),
      seat.getWidth(),
      seat.getHeight(),
      seat.getStatus().name(),
      seat.getDescription(),
      isPreferred,
      matchReason
    );
  }
}
