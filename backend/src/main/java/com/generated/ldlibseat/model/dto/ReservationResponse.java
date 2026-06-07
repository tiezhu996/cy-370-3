package com.generated.ldlibseat.model.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationResponse(
  Long id,
  Long userId,
  Long seatId,
  String seatCode,
  Integer floor,
  String areaZone,
  String seatType,
  LocalDate reserveDate,
  LocalTime startTime,
  LocalTime endTime,
  String status,
  String qrCode
) {}
