package com.generated.ldlibseat.controller;

import com.generated.ldlibseat.model.dto.CreateReservationRequest;
import com.generated.ldlibseat.model.dto.ReservationResponse;
import com.generated.ldlibseat.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/reservations", "/reservations"})
public class ReservationController {

  private final ReservationService reservationService;

  @Autowired
  public ReservationController(ReservationService reservationService) {
    this.reservationService = reservationService;
  }

  @PostMapping
  public ResponseEntity<ReservationResponse> create(
    @Valid @RequestBody CreateReservationRequest request
  ) {
    return new ResponseEntity<>(reservationService.createReservation(request), HttpStatus.CREATED);
  }

  @GetMapping("/my")
  public ResponseEntity<List<ReservationResponse>> getMyReservations() {
    return ResponseEntity.ok(reservationService.getMyReservations());
  }

  @PutMapping("/{id}/cancel")
  public ResponseEntity<ReservationResponse> cancel(@PathVariable Long id) {
    return ResponseEntity.ok(reservationService.cancelReservation(id));
  }

  @PutMapping("/{id}/checkin")
  public ResponseEntity<ReservationResponse> checkIn(@PathVariable Long id) {
    return ResponseEntity.ok(reservationService.checkIn(id));
  }

  @PutMapping("/{id}/checkout")
  public ResponseEntity<ReservationResponse> checkOut(@PathVariable Long id) {
    return ResponseEntity.ok(reservationService.checkOut(id));
  }
}
