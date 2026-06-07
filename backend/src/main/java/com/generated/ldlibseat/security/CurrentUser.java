package com.generated.ldlibseat.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class CurrentUser {

  private CurrentUser() {
  }

  public static Long getUserId() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication != null && authentication.getPrincipal() instanceof Long) {
      return (Long) authentication.getPrincipal();
    }
    return null;
  }

  public static Long requireUserId() {
    Long userId = getUserId();
    if (userId == null) {
      throw new com.generated.ldlibseat.exception.ApiException("用户未登录", 401);
    }
    return userId;
  }
}
