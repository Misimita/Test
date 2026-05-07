package org.example.project.repository;

import org.example.project.model.Trip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {
    List<Trip> findByRouteIdAndDepartureDate(Long routeId, LocalDate departureDate);
}