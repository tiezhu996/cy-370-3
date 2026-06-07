package com.generated.ldlibseat.model.dto;

public record LoginResponse(
  String token,
  String tokenType,
  Long expiresIn,
  Long userId,
  String username,
  String realName
) {}
