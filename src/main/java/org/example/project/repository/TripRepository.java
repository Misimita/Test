package org.example.project.repository;

import org.example.project.model.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, Long> {

    List<Trip> findByRoute_FromLocation_IdAndRoute_ToLocation_IdAndDepartureDate(
            Long fromLocationId, Long toLocationId, LocalDate departureDate);

    @Query("SELECT t FROM Trip t " +
            "WHERE t.departureDate >= CURRENT_DATE " +
            "ORDER BY t.departureDate ASC, t.departureTime ASC")
    List<Trip> findAllAvailableTrips();

    @Query("SELECT t FROM Trip t " +
            "LEFT JOIN FETCH t.route r " +
            "LEFT JOIN FETCH r.fromLocation " +
            "LEFT JOIN FETCH r.toLocation " +
            "LEFT JOIN FETCH t.bus " +
            "WHERE t.id = :id")
    Optional<Trip> findByIdWithDetails(@Param("id") Long id);
}