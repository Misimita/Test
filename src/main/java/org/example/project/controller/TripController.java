package org.example.project.controller;

import lombok.RequiredArgsConstructor;
import org.example.project.model.Seat;
import org.example.project.model.Trip;
import org.example.project.service.LocationService;
import org.example.project.service.SeatService;
import org.example.project.service.TripService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;
    private final SeatService seatService;
    private final LocationService locationService;

     //Tìm kiếm chuyến xe và hiển thị kết quả trên trang Home
    @GetMapping("/search")
    public String searchTrips(
            @RequestParam(required = false) Long departureId,
            @RequestParam(required = false) Long destinationId,
            @RequestParam(required = false) String departureDate,
            Model model) {

        model.addAttribute("locations", locationService.getAllLocations());

        // Chỉ thực hiện search khi có đủ điều kiện
        if (departureId != null && destinationId != null && departureDate != null && !departureDate.isEmpty()) {
            LocalDate date = LocalDate.parse(departureDate);
            List<Trip> trips = tripService.findTripsByLocationsAndDate(departureId, destinationId, date);

            model.addAttribute("trips", trips);
            model.addAttribute("selectedDepartureId", departureId);
            model.addAttribute("selectedDestinationId", destinationId);
            model.addAttribute("selectedDate", date);
            model.addAttribute("hasSearch", true);
            model.addAttribute("hasTrips", !trips.isEmpty());
        }

        return "passenger/home";
    }

     //Hiển thị sơ đồ ghế của một chuyến xe
    @GetMapping("/{tripId}/seats")
    public String viewSeatMap(@PathVariable Long tripId,
                              Authentication authentication,
                              Model model) {

        Trip trip = tripService.getTripById(tripId);

        if (trip == null) {
            model.addAttribute("error", "Không tìm thấy chuyến xe này.");
            return "error";   // hoặc redirect về home
        }

        List<Seat> seats = seatService.getSeatsByTrip(tripId);

        // Truyền dữ liệu cần thiết cho view
        model.addAttribute("trip", trip);
        model.addAttribute("seats", seats);

        // Truyền username để navbar hiển thị
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("username", authentication.getName());
        }

        return "passenger/seat-map";
    }
}