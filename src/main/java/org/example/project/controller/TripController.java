package org.example.project.controller;

import org.example.project.model.Route;
import org.example.project.model.Seat;
import org.example.project.model.Trip;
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
    private final RouteService routeService;

    public TripController(TripService tripService, SeatService seatService, RouteService routeService) {
        this.tripService = tripService;
        this.seatService = seatService;
        this.routeService = routeService;
    }

    // Trang tìm kiếm chuyến xe
    @GetMapping("/search")
    public String searchPage(Model model) {
        List<Route> routes = routeService.getAllRoutes();
        model.addAttribute("routes", routes);
        return "passenger/search-trip";
    }

    // Xử lý tìm kiếm
    @PostMapping("/search")
    public String searchTrips(@RequestParam Long routeId,
                              @RequestParam String departureDate,
                              Model model) {

        LocalDate date = LocalDate.parse(departureDate);
        List<Trip> trips = tripService.findTrips(routeId, date);

        model.addAttribute("routes", routeService.getAllRoutes()); // giữ lại dropdown
        model.addAttribute("trips", trips);
        model.addAttribute("selectedDate", date);
        model.addAttribute("selectedRouteId", routeId);

        return "passenger/search-trip";
    }

    // Xem sơ đồ ghế
    @GetMapping("/{tripId}/seats")
    public String viewSeatMap(@PathVariable Long tripId, Model model) {
        Trip trip = tripService.getTripById(tripId);
        List<Seat> seats = seatService.getSeatsByTrip(tripId);

        model.addAttribute("trip", trip);
        model.addAttribute("seats", seats);
        return "passenger/seat-map";
    }
}