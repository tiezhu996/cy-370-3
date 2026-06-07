package com.generated.ldlibseat.model.dto;

public record SeatResponse(
  Long id,
  String seatCode,
  Integer floor,
  String areaZone,
  String seatType,
  Boolean hasWindow,
  Boolean hasPower,
  Integer positionX,
  Integer positionY,
  Integer width,
  Integer height,
  String status,
  String description,
  Boolean isPreferred,
  String matchReason
) {}
