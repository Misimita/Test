package org.example.project.controller;

import org.example.project.service.LocationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/passenger")
public class PassengerController {

    private final LocationService locationService;

    public PassengerController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping("/home")
    public String passengerHome(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            model.addAttribute("username", username);
        }

        // Truyền danh sách tỉnh/thành vào trang home
        model.addAttribute("locations", locationService.getAllLocations());

        return "passenger/home";
    }
}