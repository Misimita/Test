package org.example.project.controller;

import org.example.project.model.Ticket;
import org.example.project.model.Trip;
import org.example.project.service.LocationService;
import org.example.project.service.TicketService;
import org.example.project.service.TripService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/passenger")
@RequiredArgsConstructor
public class PassengerController {

    private final LocationService locationService;
    private final TripService tripService;
    private final TicketService ticketService;

    //Trang chủ Passenger - CORE-05, CORE-07
    @GetMapping("/home")
    public String passengerHome(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("username", authentication.getName());
        }

        model.addAttribute("locations", locationService.getAllLocations());

        List<Trip> allTrips = tripService.getAllTripsAvailable();
        model.addAttribute("allTrips", allTrips);
        model.addAttribute("hasTrips", allTrips != null && !allTrips.isEmpty());

        return "passenger/home";
    }

    // CORE-07: Xem chi tiết vé của hành khách
    @GetMapping("/ticket-detail/{ticketId}")
    public String viewTicketDetail(@PathVariable Long ticketId,
                                   Authentication authentication,
                                   Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        // Lấy vé và kiểm tra quyền sở hữu
        Optional<Ticket> ticketOpt = ticketService.getTicketByIdForUser(ticketId, username);

        if (ticketOpt.isEmpty()) {
            model.addAttribute("error", "Không tìm thấy vé hoặc bạn không có quyền xem vé này.");
            return "redirect:/passenger/my-tickets";
        }

        model.addAttribute("ticket", ticketOpt.get());
        model.addAttribute("username", username);

        return "passenger/ticket-detail";
    }


    //Hiển thị danh sách vé của hành khách - CORE-09
    @GetMapping("/my-tickets")
    public String showMyTickets(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        List<Ticket> myTickets = ticketService.getTicketsByUsername(username);

        model.addAttribute("tickets", myTickets);
        model.addAttribute("username", username);

        return "passenger/my-tickets";
    }

    //Hành khách hủy vé - CORE-09
    @PostMapping("/cancel-ticket")
    public String cancelMyTicket(@RequestParam Long ticketId,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String username = authentication.getName();

        try {
            boolean success = ticketService.cancelTicket(ticketId, username);

            if (success) {
                redirectAttributes.addFlashAttribute("success", "Hủy vé thành công! Ghế đã được giải phóng.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Không thể hủy vé.");
            }
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Đã xảy ra lỗi khi hủy vé. Vui lòng thử lại sau.");
        }

        return "redirect:/passenger/my-tickets";
    }
}