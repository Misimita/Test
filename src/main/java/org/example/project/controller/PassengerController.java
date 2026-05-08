package org.example.project.controller;

import org.example.project.model.Trip;
import org.example.project.service.LocationService;
import org.example.project.service.TripService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/passenger")
public class PassengerController {

    private final LocationService locationService;
    private final TripService tripService;

    public PassengerController(LocationService locationService, TripService tripService) {
        this.locationService = locationService;
        this.tripService = tripService;
    }

    @GetMapping("/home")
    public String passengerHome(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            model.addAttribute("username", username);
        }

        model.addAttribute("locations", locationService.getAllLocations());

        List<Trip> allTrips = tripService.getAllTripsAvailable();
        model.addAttribute("allTrips", allTrips);
        model.addAttribute("hasTrips", !allTrips.isEmpty());

        return "passenger/home";
    }
}