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

    /**
     * Tìm chuyến xe theo tuyến đường và ngày đi (CORE-05)
     */
    public List<Trip> findTrips(Long routeId, LocalDate departureDate) {
        return tripRepository.findByRouteIdAndDepartureDate(routeId, departureDate);
    }

    /**
     * Lấy chi tiết một chuyến xe
     */
    public Trip getTripById(Long id) {
        return tripRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyến xe với ID: " + id));
    }

    /**
     * Lấy tất cả chuyến xe (dùng cho test hoặc admin)
     */
    public List<Trip> getAllTrips() {
        return tripRepository.findAll();
    }

    /**
     * Lưu chuyến xe (sẽ dùng sau khi Admin quản lý chuyến)
     */
    public Trip saveTrip(Trip trip) {
        return tripRepository.save(trip);
    }

    /**
     * Xóa chuyến xe
     */
    public void deleteTrip(Long id) {
        tripRepository.deleteById(id);
    }
}