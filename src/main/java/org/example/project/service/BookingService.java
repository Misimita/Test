package org.example.project.service;

import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
@Transactional
public class BookingService {

    private final TicketRepository ticketRepository;
    private final SeatRepository seatRepository;
    private final TripRepository tripRepository;
    private final UserRepository userRepository;

    //CORE-06: Đặt vé với Transaction & Pessimistic Lock
    public Ticket bookTicket(Long tripId, Long seatId, String passengerName,
                             String phone, String email) {

        validateInput(passengerName, phone);

        User currentUser = getCurrentUser();

        // ==================== CORE LOGIC ====================
        Seat seat = seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() -> new RuntimeException("Ghế không tồn tại hoặc không khả dụng"));

        if (seat.getStatus() != SeatStatus.AVAILABLE) {
            throw new RuntimeException("Ghế này đã được đặt bởi người khác. Vui lòng chọn ghế khác");
        }

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Chuyến xe không tồn tại"));

        // Cập nhật trạng thái ghế
        seat.setStatus(SeatStatus.PENDING);
        seatRepository.save(seat);

        // Tạo vé
        Ticket ticket = createTicket(trip, seat, currentUser, passengerName, phone, email);

        return ticketRepository.save(ticket);
    }

    private void validateInput(String passengerName, String phone) {
        if (passengerName == null || passengerName.trim().isEmpty()) {
            throw new RuntimeException("Họ và tên không được để trống!");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new RuntimeException("Số điện thoại không được để trống!");
        }
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            throw new RuntimeException("Bạn chưa đăng nhập!");
        }

        String username = auth.getName();
        User user = userRepository.findByUsername(username);

        if (user == null) {
            throw new RuntimeException("Không tìm thấy thông tin người dùng!");
        }

        return user;
    }

    private Ticket createTicket(Trip trip, Seat seat, User user,
                                String passengerName, String phone, String email) {

        Ticket ticket = new Ticket();
        ticket.setTrip(trip);
        ticket.setSeat(seat);
        ticket.setUser(user);
        ticket.setPassengerName(passengerName.trim());
        ticket.setPhone(phone.trim());
        ticket.setEmail(email != null ? email.trim() : null);
        ticket.setTotalPrice(trip.getPrice());
        ticket.setStatus(TicketStatus.PENDING);
        ticket.setBookingTime(LocalDateTime.now());
        ticket.setTicketCode(generateTicketCode());

        return ticket;
    }

    private String generateTicketCode() {
        return "TICKET-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}