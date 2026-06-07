package com.generated.ldlibseat.controller;

import com.generated.ldlibseat.model.dto.UserPreferenceResponse;
import com.generated.ldlibseat.service.UserPreferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping({"/api/preferences", "/preferences"})
public class PreferenceController {

  private final UserPreferenceService userPreferenceService;

  @Autowired
  public PreferenceController(UserPreferenceService userPreferenceService) {
    this.userPreferenceService = userPreferenceService;
  }

  @GetMapping("/me")
  public ResponseEntity<UserPreferenceResponse> getMyPreference() {
    return ResponseEntity.ok(userPreferenceService.getCurrentUserPreference());
  }

  @PostMapping("/recalculate")
  public ResponseEntity<UserPreferenceResponse> recalculate() {
    Long userId = com.generated.ldlibseat.security.CurrentUser.requireUserId();
    return ResponseEntity.ok(userPreferenceService.calculateAndUpdatePreference(userId));
  }

  @PutMapping("/me")
  public ResponseEntity<UserPreferenceResponse> updateManual(
    @RequestBody Map<String, Object> request
  ) {
    Integer preferredFloor = request.get("preferredFloor") != null
      ? ((Number) request.get("preferredFloor")).intValue()
      : null;
    String preferredSeatType = request.get("preferredSeatType") != null
      ? request.get("preferredSeatType").toString()
      : null;
    String preferredArea = request.get("preferredArea") != null
      ? request.get("preferredArea").toString()
      : null;
    Boolean preferWindow = request.get("preferWindow") != null
      ? (Boolean) request.get("preferWindow")
      : null;
    Boolean preferPower = request.get("preferPower") != null
      ? (Boolean) request.get("preferPower")
      : null;

    return ResponseEntity.ok(userPreferenceService.updateManualPreference(
      preferredFloor,
      preferredSeatType,
      preferredArea,
      preferWindow,
      preferPower
    ));
  }
}
