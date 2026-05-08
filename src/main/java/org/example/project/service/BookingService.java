package org.example.project.service;

import org.example.project.dto.SeatStatus;
import org.example.project.dto.TicketStatus;
import org.example.project.model.Seat;
import org.example.project.model.Ticket;
import org.example.project.model.Trip;
import org.example.project.model.User;
import org.example.project.repository.SeatRepository;
import org.example.project.repository.TicketRepository;
import org.example.project.repository.TripRepository;
import org.example.project.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class BookingService {

    private final TicketRepository ticketRepository;
    private final SeatRepository seatRepository;
    private final TripRepository tripRepository;
    private final UserRepository userRepository;

    public BookingService(TicketRepository ticketRepository,
                          SeatRepository seatRepository,
                          TripRepository tripRepository,
                          UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.seatRepository = seatRepository;
        this.tripRepository = tripRepository;
        this.userRepository = userRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public Ticket bookTicket(Long tripId, Long seatId, String passengerName,
                             String phone, String email) {

        // Debug input
        System.out.println("=== DEBUG INPUT ===");
        System.out.println("passengerName = " + passengerName);
        System.out.println("phone = " + phone);
        System.out.println("email = " + email);

        if (passengerName == null || passengerName.trim().isEmpty()) {
            throw new RuntimeException("Họ và tên không được để trống!");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new RuntimeException("Số điện thoại không được để trống!");
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getName())) {
            throw new RuntimeException("Bạn chưa đăng nhập!");
        }

        User currentUser;
        if (authentication.getPrincipal() instanceof User) {
            currentUser = (User) authentication.getPrincipal();
        } else {
            String username = authentication.getName();
            currentUser = userRepository.findByUsername(username);
            if (currentUser == null) {
                throw new RuntimeException("Không tìm thấy người dùng!");
            }
        }

        // ==================== CORE LOGIC ====================
        Seat seat = seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() -> new RuntimeException("Ghế không tồn tại"));

        if (seat.getStatus() != SeatStatus.AVAILABLE) {
            throw new RuntimeException("Ghế này đã được đặt!");
        }

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Chuyến xe không tồn tại"));

        seat.setStatus(SeatStatus.PENDING);
        seatRepository.save(seat);

        Ticket ticket = new Ticket();
        ticket.setTrip(trip);
        ticket.setSeat(seat);
        ticket.setUser(currentUser);
        ticket.setPassengerName(passengerName.trim());
        ticket.setPhone(phone.trim());           // ← set vào phone
        ticket.setEmail(email != null ? email.trim() : null);
        ticket.setTotalPrice(trip.getPrice());
        ticket.setStatus(TicketStatus.PENDING);
        ticket.setBookingTime(LocalDateTime.now());
        ticket.setTicketCode("TICKET-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        return ticketRepository.save(ticket);
    }
}