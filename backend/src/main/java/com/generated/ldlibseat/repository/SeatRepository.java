package com.generated.ldlibseat.repository;

import com.generated.ldlibseat.model.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
  List<Seat> findByFloor(Integer floor);

  List<Seat> findByFloorAndAreaZone(Integer floor, String areaZone);

  @Query("SELECT DISTINCT s.floor FROM Seat s ORDER BY s.floor")
  List<Integer> findAllFloors();

  @Query("SELECT DISTINCT s.areaZone FROM Seat s WHERE s.floor = ?1 ORDER BY s.areaZone")
  List<String> findAreasByFloor(Integer floor);
}
