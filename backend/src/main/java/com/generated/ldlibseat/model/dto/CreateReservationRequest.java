package com.generated.ldlibseat.model.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record CreateReservationRequest(
  @NotNull(message = "座位ID不能为空")
  Long seatId,

  @NotNull(message = "预约日期不能为空")
  LocalDate reserveDate,

  @NotNull(message = "开始时间不能为空")
  LocalTime startTime,

  @NotNull(message = "结束时间不能为空")
  LocalTime endTime
) {}
