package org.example.project.controller;

import org.example.project.model.Ticket;
import org.example.project.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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

     //API đặt vé (được gọi từ seat-map.js)
    @PostMapping("/book")
    public ResponseEntity<?> bookTicket(
            @RequestParam Long tripId,
            @RequestParam Long seatId,
            @RequestParam String passengerName,
            @RequestParam String phone,
            @RequestParam String email,
            Authentication authentication) {   // ← Thêm để biết user nào đang đặt

        try {
            // Gọi service để đặt vé
            Ticket ticket = bookingService.bookTicket(tripId, seatId, passengerName, phone, email);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "ticketCode", ticket.getTicketCode(),
                    "message", "Đặt vé thành công!"
            ));

        } catch (IllegalStateException e) {
            // Lỗi business logic (ghế đã có người đặt, chuyến không tồn tại...)
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            // Lỗi bất ngờ
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "message", "Có lỗi xảy ra khi đặt vé. Vui lòng thử lại!"
            ));
        }
    }
}