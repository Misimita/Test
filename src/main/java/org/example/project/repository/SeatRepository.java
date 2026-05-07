package org.example.project.repository;

import org.example.project.model.Seat;
import org.example.project.dto.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByTripId(Long tripId);
    List<Seat> findByTripIdAndStatus(Long tripId, SeatStatus status);
}