package org.example.project.repository;

import org.example.project.model.Seat;
import org.example.project.dto.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByTripIdOrderBySeatNumber(Long tripId);

    // Thêm method này để debug
    long countByTripId(Long tripId);
}