package com.generated.ldlibseat.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.generated.ldlibseat.model.dto.PreferenceStatsItem;
import com.generated.ldlibseat.model.dto.UserPreferenceResponse;
import com.generated.ldlibseat.model.entity.Reservation;
import com.generated.ldlibseat.model.entity.Seat;
import com.generated.ldlibseat.model.entity.UserPreference;
import com.generated.ldlibseat.repository.ReservationRepository;
import com.generated.ldlibseat.repository.SeatRepository;
import com.generated.ldlibseat.repository.UserPreferenceRepository;
import com.generated.ldlibseat.security.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserPreferenceService {

  private static final Logger log = LoggerFactory.getLogger(UserPreferenceService.class);
  private static final double PREFERENCE_THRESHOLD = 0.4;

  private final UserPreferenceRepository userPreferenceRepository;
  private final ReservationRepository reservationRepository;
  private final SeatRepository seatRepository;
  private final ObjectMapper objectMapper;

  @Autowired
  public UserPreferenceService(
    UserPreferenceRepository userPreferenceRepository,
    ReservationRepository reservationRepository,
    SeatRepository seatRepository,
    ObjectMapper objectMapper
  ) {
    this.userPreferenceRepository = userPreferenceRepository;
    this.reservationRepository = reservationRepository;
    this.seatRepository = seatRepository;
    this.objectMapper = objectMapper;
  }

  @Transactional(readOnly = true)
  public UserPreferenceResponse getCurrentUserPreference() {
    Long userId = CurrentUser.requireUserId();
    return getUserPreference(userId);
  }

  @Transactional(readOnly = true)
  public UserPreferenceResponse getUserPreference(Long userId) {
    UserPreference preference = userPreferenceRepository.findByUserId(userId)
      .orElse(null);

    if (preference == null || preference.getTotalReservations() == 0) {
      return new UserPreferenceResponse(
        userId,
        null, null, null, null, null, 0,
        Collections.emptyList(),
        Collections.emptyList(),
        Collections.emptyList()
      );
    }

    return toResponse(preference);
  }

  @Transactional
  public UserPreferenceResponse calculateAndUpdatePreference(Long userId) {
    log.info("开始计算用户 {} 的预约偏好", userId);

    List<Reservation> reservations = reservationRepository.findUserReservationHistory(userId);
    log.info("找到用户 {} 条历史预约记录", reservations.size());

    if (reservations.isEmpty()) {
      return new UserPreferenceResponse(
        userId,
        null, null, null, null, null, 0,
        Collections.emptyList(),
        Collections.emptyList(),
        Collections.emptyList()
      );
    }

    List<Long> seatIds = reservations.stream()
      .map(Reservation::getSeatId)
      .distinct()
      .toList();

    Map<Long, Seat> seatMap = seatRepository.findAllById(seatIds).stream()
      .collect(Collectors.toMap(Seat::getId, s -> s));

    Map<Integer, Integer> floorCounts = new HashMap<>();
    Map<String, Integer> seatTypeCounts = new HashMap<>();
    Map<String, Integer> areaCounts = new HashMap<>();
    int windowCount = 0;
    int powerCount = 0;

    for (Reservation reservation : reservations) {
      Seat seat = seatMap.get(reservation.getSeatId());
      if (seat == null) continue;

      floorCounts.merge(seat.getFloor(), 1, Integer::sum);
      seatTypeCounts.merge(seat.getSeatType().name(), 1, Integer::sum);
      String areaKey = seat.getFloor() + "-" + seat.getAreaZone();
      areaCounts.merge(areaKey, 1, Integer::sum);

      if (Boolean.TRUE.equals(seat.getHasWindow())) windowCount++;
      if (Boolean.TRUE.equals(seat.getHasPower())) powerCount++;
    }

    int total = reservations.size();

    List<PreferenceStatsItem> floorStats = buildStats(floorCounts, total,
      k -> k + "楼", v -> v);
    List<PreferenceStatsItem> seatTypeStats = buildStats(seatTypeCounts, total,
      this::getSeatTypeLabel, v -> v);
    List<PreferenceStatsItem> areaStats = buildStats(areaCounts, total,
      k -> k, v -> v);

    Integer preferredFloor = findTopPreference(floorStats, PREFERENCE_THRESHOLD)
      .map(item -> Integer.parseInt(item.key().replace("楼", "")))
      .orElse(null);

    String preferredSeatType = findTopPreference(seatTypeStats, PREFERENCE_THRESHOLD)
      .map(PreferenceStatsItem::key)
      .orElse(null);

    String preferredArea = findTopPreference(areaStats, PREFERENCE_THRESHOLD)
      .map(PreferenceStatsItem::key)
      .orElse(null);

    boolean preferWindow = (double) windowCount / total >= PREFERENCE_THRESHOLD;
    boolean preferPower = (double) powerCount / total >= PREFERENCE_THRESHOLD;

    UserPreference preference = userPreferenceRepository.findByUserId(userId)
      .orElse(new UserPreference());

    preference.setUserId(userId);
    preference.setPreferredFloor(preferredFloor);
    preference.setPreferredSeatType(preferredSeatType);
    preference.setPreferredArea(preferredArea);
    preference.setPreferWindow(preferWindow);
    preference.setPreferPower(preferPower);
    preference.setTotalReservations(total);
    preference.setFloorStats(toJson(floorStats));
    preference.setSeatTypeStats(toJson(seatTypeStats));
    preference.setAreaStats(toJson(areaStats));

    preference = userPreferenceRepository.save(preference);
    log.info("用户 {} 偏好计算完成: 偏好楼层={}, 偏好座位类型={}",
      userId, preferredFloor, preferredSeatType);

    return toResponse(preference);
  }

  @Transactional
  public UserPreferenceResponse updateManualPreference(
    Integer preferredFloor,
    String preferredSeatType,
    String preferredArea,
    Boolean preferWindow,
    Boolean preferPower
  ) {
    Long userId = CurrentUser.requireUserId();
    UserPreference preference = userPreferenceRepository.findByUserId(userId)
      .orElse(new UserPreference());

    preference.setUserId(userId);

    if (preferredFloor != null) {
      preference.setPreferredFloor(preferredFloor);
    }
    if (preferredSeatType != null && !preferredSeatType.isEmpty()) {
      preference.setPreferredSeatType(preferredSeatType);
    }
    if (preferredArea != null && !preferredArea.isEmpty()) {
      preference.setPreferredArea(preferredArea);
    }
    if (preferWindow != null) {
      preference.setPreferWindow(preferWindow);
    }
    if (preferPower != null) {
      preference.setPreferPower(preferPower);
    }

    preference = userPreferenceRepository.save(preference);
    return toResponse(preference);
  }

  @Transactional
  public void recalculateAfterReservation(Long userId) {
    calculateAndUpdatePreference(userId);
  }

  @Transactional(readOnly = true)
  public List<Seat> matchPreferredSeats(List<Seat> seats, UserPreferenceResponse preference) {
    if (preference == null || preference.totalReservations() == 0) {
      return seats;
    }

    for (Seat seat : seats) {
      calculateMatchScore(seat, preference);
    }

    return seats;
  }

  public String calculateMatchReason(Seat seat, UserPreferenceResponse preference) {
    if (preference == null || preference.totalReservations() == 0) {
      return null;
    }

    List<String> reasons = new ArrayList<>();

    if (preference.preferredFloor() != null
        && preference.preferredFloor().equals(seat.getFloor())) {
      reasons.add("常用楼层");
    }
    if (preference.preferredSeatType() != null
        && preference.preferredSeatType().equals(seat.getSeatType().name())) {
      reasons.add(getSeatTypeLabel(seat.getSeatType().name()));
    }
    if (preference.preferredArea() != null) {
      String areaKey = seat.getFloor() + "-" + seat.getAreaZone();
      if (preference.preferredArea().equals(areaKey)) {
        reasons.add(seat.getAreaZone());
      }
    }
    if (Boolean.TRUE.equals(preference.preferWindow())
        && Boolean.TRUE.equals(seat.getHasWindow())) {
      reasons.add("靠窗");
    }
    if (Boolean.TRUE.equals(preference.preferPower())
        && Boolean.TRUE.equals(seat.getHasPower())) {
      reasons.add("带电源");
    }

    return reasons.isEmpty() ? null : String.join(" · ", reasons);
  }

  public boolean isPreferredSeat(Seat seat, UserPreferenceResponse preference) {
    if (preference == null || preference.totalReservations() == 0) {
      return false;
    }

    int matchCount = 0;

    if (preference.preferredFloor() != null
        && preference.preferredFloor().equals(seat.getFloor())) {
      matchCount++;
    }
    if (preference.preferredSeatType() != null
        && preference.preferredSeatType().equals(seat.getSeatType().name())) {
      matchCount++;
    }
    if (Boolean.TRUE.equals(preference.preferWindow())
        && Boolean.TRUE.equals(seat.getHasWindow())) {
      matchCount++;
    }
    if (Boolean.TRUE.equals(preference.preferPower())
        && Boolean.TRUE.equals(seat.getHasPower())) {
      matchCount++;
    }

    return matchCount >= 2;
  }

  private void calculateMatchScore(Seat seat, UserPreferenceResponse preference) {
  }

  private <K> List<PreferenceStatsItem> buildStats(
    Map<K, Integer> counts,
    int total,
    java.util.function.Function<K, String> keyMapper,
    java.util.function.Function<K, String> labelMapper
  ) {
    return counts.entrySet().stream()
      .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
      .map(entry -> {
        K key = entry.getKey();
        int count = entry.getValue();
        double percentage = total > 0 ? (double) count / total * 100 : 0;
        return new PreferenceStatsItem(
          keyMapper.apply(key),
          labelMapper.apply(key),
          count,
          Math.round(percentage * 10) / 10.0
        );
      })
      .toList();
  }

  private Optional<PreferenceStatsItem> findTopPreference(
    List<PreferenceStatsItem> stats,
    double threshold
  ) {
    if (stats.isEmpty()) return Optional.empty();
    PreferenceStatsItem top = stats.get(0);
    if (top.percentage() >= threshold * 100) {
      return Optional.of(top);
    }
    return Optional.empty();
  }

  private String getSeatTypeLabel(String type) {
    return switch (type) {
      case "STUDY" -> "学习位";
      case "SOFA" -> "沙发位";
      case "DISCUSSION" -> "研讨位";
      case "SILENT" -> "静音位";
      default -> type;
    };
  }

  private String toJson(Object obj) {
    try {
      return objectMapper.writeValueAsString(obj);
    } catch (Exception e) {
      return "[]";
    }
  }

  private List<PreferenceStatsItem> fromJson(String json) {
    if (json == null || json.isEmpty()) {
      return Collections.emptyList();
    }
    try {
      return objectMapper.readValue(json, new TypeReference<List<PreferenceStatsItem>>() {});
    } catch (Exception e) {
      return Collections.emptyList();
    }
  }

  private UserPreferenceResponse toResponse(UserPreference preference) {
    return new UserPreferenceResponse(
      preference.getUserId(),
      preference.getPreferredFloor(),
      preference.getPreferredSeatType(),
      preference.getPreferredArea(),
      preference.getPreferWindow(),
      preference.getPreferPower(),
      preference.getTotalReservations(),
      fromJson(preference.getFloorStats()),
      fromJson(preference.getSeatTypeStats()),
      fromJson(preference.getAreaStats())
    );
  }
}
