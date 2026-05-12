package org.example.project.service;

import lombok.RequiredArgsConstructor;
import org.example.project.model.Trip;
import org.example.project.repository.TripRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;

    public List<Trip> findTripsByLocationsAndDate(Long departureId, Long destinationId, LocalDate departureDate) {
        return tripRepository.findByRoute_FromLocation_IdAndRoute_ToLocation_IdAndDepartureDate(
                departureId, destinationId, departureDate);
    }

    // Trong TripService.java
    public Trip getTripById(Long id) {
        return tripRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyến xe ID: " + id));
    }

    public List<Trip> getAllTripsAvailable() {
        return tripRepository.findAllAvailableTrips();
    }
}