package com.generated.ldlibseat.controller;

import com.generated.ldlibseat.model.dto.SeatResponse;
import com.generated.ldlibseat.service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/seats", "/seats"})
public class SeatController {

  private final SeatService seatService;

  @Autowired
  public SeatController(SeatService seatService) {
    this.seatService = seatService;
  }

  @GetMapping("/floors")
  public ResponseEntity<List<Integer>> getFloors() {
    return ResponseEntity.ok(seatService.getAllFloors());
  }

  @GetMapping("/floors/{floor}/areas")
  public ResponseEntity<List<String>> getAreas(@PathVariable Integer floor) {
    return ResponseEntity.ok(seatService.getAreasByFloor(floor));
  }

  @GetMapping("/floors/{floor}")
  public ResponseEntity<List<SeatResponse>> getSeatsByFloor(
    @PathVariable Integer floor,
    @RequestParam(defaultValue = "true") boolean applyPreference
  ) {
    return ResponseEntity.ok(seatService.getSeatsByFloor(floor, applyPreference));
  }

  @GetMapping("/recommended-floor")
  public ResponseEntity<Map<String, Integer>> getRecommendedFloor() {
    Integer floor = seatService.getRecommendedFloor();
    return ResponseEntity.ok(Map.of("floor", floor));
  }

  @GetMapping("/{id}")
  public ResponseEntity<SeatResponse> getSeatById(
    @PathVariable Long id,
    @RequestParam(defaultValue = "true") boolean applyPreference
  ) {
    return ResponseEntity.ok(seatService.getSeatResponseById(id, applyPreference));
  }
}
