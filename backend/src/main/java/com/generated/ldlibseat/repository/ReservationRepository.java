package com.generated.ldlibseat.repository;

import com.generated.ldlibseat.model.entity.Reservation;
import com.generated.ldlibseat.model.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
  List<Reservation> findByUserIdOrderByCreatedAtDesc(Long userId);

  List<Reservation> findByUserIdAndStatusNot(Long userId, ReservationStatus status);

  @Query("SELECT r FROM Reservation r WHERE r.seatId = :seatId " +
         "AND r.reserveDate = :reserveDate " +
         "AND r.status NOT IN ('CANCELLED', 'EXPIRED') " +
         "AND ((r.startTime < :endTime AND r.endTime > :startTime))")
  List<Reservation> findConflictingReservations(
    @Param("seatId") Long seatId,
    @Param("reserveDate") LocalDate reserveDate,
    @Param("startTime") LocalTime startTime,
    @Param("endTime") LocalTime endTime
  );

  @Query("SELECT r FROM Reservation r JOIN r.seat s WHERE r.userId = :userId " +
         "AND r.status IN ('COMPLETED', 'CHECKED_IN', 'RESERVED') " +
         "ORDER BY r.createdAt DESC")
  List<Reservation> findUserReservationHistory(@Param("userId") Long userId);
}
