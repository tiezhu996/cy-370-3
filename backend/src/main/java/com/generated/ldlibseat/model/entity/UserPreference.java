package com.generated.ldlibseat.model.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_preferences")
public class UserPreference {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "user_id", nullable = false, unique = true)
  private Long userId;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", insertable = false, updatable = false)
  private User user;

  @Column(name = "preferred_floor")
  private Integer preferredFloor;

  @Column(name = "preferred_seat_type", length = 30)
  private String preferredSeatType;

  @Column(name = "preferred_area", length = 50)
  private String preferredArea;

  @Column(name = "prefer_window")
  private Boolean preferWindow;

  @Column(name = "prefer_power")
  private Boolean preferPower;

  @Column(name = "floor_stats", columnDefinition = "TEXT")
  private String floorStats;

  @Column(name = "seat_type_stats", columnDefinition = "TEXT")
  private String seatTypeStats;

  @Column(name = "area_stats", columnDefinition = "TEXT")
  private String areaStats;

  @Column(name = "total_reservations", nullable = false)
  private Integer totalReservations = 0;

  @Column(name = "last_updated")
  private LocalDateTime lastUpdated;

  @Column(name = "created_at", updatable = false)
  private LocalDateTime createdAt;

  @PrePersist
  protected void onCreate() {
    createdAt = LocalDateTime.now();
    lastUpdated = LocalDateTime.now();
  }

  @PreUpdate
  protected void onUpdate() {
    lastUpdated = LocalDateTime.now();
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getUserId() {
    return userId;
  }

  public void setUserId(Long userId) {
    this.userId = userId;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public Integer getPreferredFloor() {
    return preferredFloor;
  }

  public void setPreferredFloor(Integer preferredFloor) {
    this.preferredFloor = preferredFloor;
  }

  public String getPreferredSeatType() {
    return preferredSeatType;
  }

  public void setPreferredSeatType(String preferredSeatType) {
    this.preferredSeatType = preferredSeatType;
  }

  public String getPreferredArea() {
    return preferredArea;
  }

  public void setPreferredArea(String preferredArea) {
    this.preferredArea = preferredArea;
  }

  public Boolean getPreferWindow() {
    return preferWindow;
  }

  public void setPreferWindow(Boolean preferWindow) {
    this.preferWindow = preferWindow;
  }

  public Boolean getPreferPower() {
    return preferPower;
  }

  public void setPreferPower(Boolean preferPower) {
    this.preferPower = preferPower;
  }

  public String getFloorStats() {
    return floorStats;
  }

  public void setFloorStats(String floorStats) {
    this.floorStats = floorStats;
  }

  public String getSeatTypeStats() {
    return seatTypeStats;
  }

  public void setSeatTypeStats(String seatTypeStats) {
    this.seatTypeStats = seatTypeStats;
  }

  public String getAreaStats() {
    return areaStats;
  }

  public void setAreaStats(String areaStats) {
    this.areaStats = areaStats;
  }

  public Integer getTotalReservations() {
    return totalReservations;
  }

  public void setTotalReservations(Integer totalReservations) {
    this.totalReservations = totalReservations;
  }

  public LocalDateTime getLastUpdated() {
    return lastUpdated;
  }

  public void setLastUpdated(LocalDateTime lastUpdated) {
    this.lastUpdated = lastUpdated;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }
}
