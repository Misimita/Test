package org.example.project.service;

import org.example.project.model.Seat;
import org.example.project.dto.SeatStatus;
import org.example.project.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SeatService {

    private final SeatRepository seatRepository;

    public SeatService(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    public List<Seat> getSeatsByTrip(Long tripId) {
        return seatRepository.findByTripIdOrderBySeatNumber(tripId);
    }

    @Transactional
    public boolean holdSeats(List<Long> seatIds) {
        for (Long seatId : seatIds) {
            Seat seat = seatRepository.findById(seatId).orElse(null);
            if (seat == null || seat.getStatus() != SeatStatus.AVAILABLE) {
                return false;
            }
            seat.setStatus(SeatStatus.PENDING);
            seatRepository.save(seat);
        }
        return true;
    }
}