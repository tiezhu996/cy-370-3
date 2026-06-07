package com.generated.ldlibseat.model.dto;

import java.util.List;

public record UserPreferenceResponse(
  Long userId,
  Integer preferredFloor,
  String preferredSeatType,
  String preferredArea,
  Boolean preferWindow,
  Boolean preferPower,
  Integer totalReservations,
  List<PreferenceStatsItem> floorStats,
  List<PreferenceStatsItem> seatTypeStats,
  List<PreferenceStatsItem> areaStats
) {}
