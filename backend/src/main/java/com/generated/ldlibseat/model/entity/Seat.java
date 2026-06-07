package com.generated.ldlibseat.model.entity;

import com.generated.ldlibseat.model.enums.SeatStatus;
import com.generated.ldlibseat.model.enums.SeatType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "seats")
public class Seat {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "seat_code", nullable = false, unique = true, length = 30)
  private String seatCode;

  @Column(nullable = false)
  private Integer floor;

  @Column(name = "area_zone", nullable = false, length = 50)
  private String areaZone;

  @Enumerated(EnumType.STRING)
  @Column(name = "seat_type", nullable = false, length = 30)
  private SeatType seatType;

  @Column(name = "has_window", nullable = false)
  private Boolean hasWindow = false;

  @Column(name = "has_power", nullable = false)
  private Boolean hasPower = false;

  @Column(name = "position_x", nullable = false)
  private Integer positionX;

  @Column(name = "position_y", nullable = false)
  private Integer positionY;

  @Column(nullable = false)
  private Integer width = 40;

  @Column(nullable = false)
  private Integer height = 40;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private SeatStatus status = SeatStatus.AVAILABLE;

  @Column(length = 200)
  private String description;

  @Column(name = "created_at", updatable = false)
  private LocalDateTime createdAt;

  @PrePersist
  protected void onCreate() {
    createdAt = LocalDateTime.now();
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getSeatCode() {
    return seatCode;
  }

  public void setSeatCode(String seatCode) {
    this.seatCode = seatCode;
  }

  public Integer getFloor() {
    return floor;
  }

  public void setFloor(Integer floor) {
    this.floor = floor;
  }

  public String getAreaZone() {
    return areaZone;
  }

  public void setAreaZone(String areaZone) {
    this.areaZone = areaZone;
  }

  public SeatType getSeatType() {
    return seatType;
  }

  public void setSeatType(SeatType seatType) {
    this.seatType = seatType;
  }

  public Boolean getHasWindow() {
    return hasWindow;
  }

  public void setHasWindow(Boolean hasWindow) {
    this.hasWindow = hasWindow;
  }

  public Boolean getHasPower() {
    return hasPower;
  }

  public void setHasPower(Boolean hasPower) {
    this.hasPower = hasPower;
  }

  public Integer getPositionX() {
    return positionX;
  }

  public void setPositionX(Integer positionX) {
    this.positionX = positionX;
  }

  public Integer getPositionY() {
    return positionY;
  }

  public void setPositionY(Integer positionY) {
    this.positionY = positionY;
  }

  public Integer getWidth() {
    return width;
  }

  public void setWidth(Integer width) {
    this.width = width;
  }

  public Integer getHeight() {
    return height;
  }

  public void setHeight(Integer height) {
    this.height = height;
  }

  public SeatStatus getStatus() {
    return status;
  }

  public void setStatus(SeatStatus status) {
    this.status = status;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }
}
