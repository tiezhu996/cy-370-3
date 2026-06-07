package com.generated.ldlibseat.controller;

import com.generated.ldlibseat.model.dto.LoginRequest;
import com.generated.ldlibseat.model.dto.LoginResponse;
import com.generated.ldlibseat.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/auth", "/auth"})
public class AuthController {

  private final AuthService authService;

  @Autowired
  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/login")
  public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
    return ResponseEntity.ok(authService.login(request));
  }

  @GetMapping("/me")
  public ResponseEntity<?> getCurrentUser() {
    return ResponseEntity.ok(authService.getCurrentUser());
  }
}
