package org.example.project.service;

import lombok.RequiredArgsConstructor;
import org.example.project.model.Seat;
import org.example.project.dto.SeatStatus;
import org.example.project.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;

    public List<Seat> getSeatsByTrip(Long tripId) {
        return seatRepository.findByTripIdOrderBySeatNumber(tripId);
    }
}