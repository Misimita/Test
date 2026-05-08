package org.example.project.controller;

import org.example.project.model.Ticket;
import org.example.project.model.User;
import org.example.project.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/tickets")
public class TicketController {

    private final BookingService bookingService;

    public TicketController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/book")
    public ResponseEntity<?> bookTicket(
            @RequestParam Long tripId,
            @RequestParam Long seatId,
            @RequestParam String passengerName,
            @RequestParam String phone,
            @RequestParam String email) {

        try {
            Ticket ticket = bookingService.bookTicket(tripId, seatId, passengerName, phone, email);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "ticketCode", ticket.getTicketCode(),
                    "message", "Đặt vé thành công!"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    // Inner class đơn giản để trả response
    private record SuccessResponse(String message, String ticketCode) {}
    private record ErrorResponse(String message) {}
}