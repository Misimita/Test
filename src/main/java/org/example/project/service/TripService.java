package org.example.project.service;

import org.example.project.model.Trip;
import org.example.project.repository.TripRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class TripService {

    private final TripRepository tripRepository;

    public TripService(TripRepository tripRepository) {
        this.tripRepository = tripRepository;
    }

    public List<Trip> findTripsByLocationsAndDate(Long departureId, Long destinationId, LocalDate departureDate) {
        return tripRepository.findByRoute_FromLocation_IdAndRoute_ToLocation_IdAndDepartureDate(
                departureId, destinationId, departureDate);
    }

    public Trip getTripById(Long id) {
        return tripRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyến xe với ID: " + id));
    }
}