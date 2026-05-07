package org.example.project.controller;

import org.example.project.model.Route;
import org.example.project.model.Seat;
import org.example.project.model.Trip;
import org.example.project.service.LocationService;
import org.example.project.service.RouteService;
import org.example.project.service.SeatService;
import org.example.project.service.TripService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/trips")
public class TripController {

    private final TripService tripService;
    private final SeatService seatService;
    private final LocationService locationService;
    private final RouteService routeService;

    public TripController(TripService tripService, SeatService seatService,
                          LocationService locationService, RouteService routeService) {
        this.tripService = tripService;
        this.seatService = seatService;
        this.locationService = locationService;
        this.routeService = routeService;
    }

    // Tìm kiếm chuyến và hiển thị luôn trên trang home
    @GetMapping("/search")
    public String searchTrips(
            @RequestParam(required = false) Long departureId,
            @RequestParam(required = false) Long destinationId,
            @RequestParam(required = false) String departureDate,
            Model model) {

        // Luôn truyền danh sách locations để form không bị mất
        model.addAttribute("locations", locationService.getAllLocations());

        if (departureId != null && destinationId != null && departureDate != null && !departureDate.isEmpty()) {
            LocalDate date = LocalDate.parse(departureDate);
            List<Trip> trips = tripService.findTripsByLocationsAndDate(departureId, destinationId, date);

            model.addAttribute("trips", trips);
            model.addAttribute("selectedDepartureId", departureId);
            model.addAttribute("selectedDestinationId", destinationId);
            model.addAttribute("selectedDate", date);
            model.addAttribute("hasSearch", true);   // Để Thymeleaf biết đã tìm kiếm
        }

        return "passenger/home";   // ← Quay về home và hiển thị kết quả bên dưới
    }

    @GetMapping("/{tripId}/seats")
    public String viewSeatMap(@PathVariable Long tripId, Model model) {
        Trip trip = tripService.getTripById(tripId);
        List<Seat> seats = seatService.getSeatsByTrip(tripId);

        model.addAttribute("trip", trip);
        model.addAttribute("seats", seats);
        return "passenger/seat-map";
    }
}