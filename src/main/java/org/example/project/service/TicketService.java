package org.example.project.service;

import lombok.RequiredArgsConstructor;
import org.example.project.dto.SeatStatus;
import org.example.project.dto.TicketStatus;
import org.example.project.model.Seat;
import org.example.project.model.Ticket;
import org.example.project.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;

    //CORE-07: Xem chi tiết vé theo mã vé + số điện thoại
    @Transactional(readOnly = true)
    public Optional<Ticket> getTicketDetail(String ticketCode, String phone) {
        if (ticketCode == null || phone == null) {
            return Optional.empty();
        }
        return ticketRepository.findTicketWithDetails(ticketCode.trim(), phone.trim());
    }

     // CORE-09: Lấy danh sách vé của hành khách
    @Transactional(readOnly = true)
    public List<Ticket> getTicketsByUsername(String username) {
        if (username == null || username.isBlank()) {
            return List.of();
        }
        return ticketRepository.findByUserUsernameOrderByBookingTimeDesc(username);
    }

    // CORE-08: Nhân viên duyệt vé (PENDING → PAID)
    @Transactional
    public boolean confirmTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId).orElse(null);
        if (ticket == null || ticket.getStatus() != TicketStatus.PENDING) {
            return false;
        }

        ticket.setStatus(TicketStatus.PAID);
        ticketRepository.save(ticket);
        return true;
    }

    //CORE-09: Hành khách hủy vé (trước 12 tiếng)
    @Transactional
    public boolean cancelTicket(Long ticketId, String username) {
        Ticket ticket = ticketRepository.findById(ticketId).orElse(null);
        if (ticket == null) {
            return false;
        }

        // Kiểm tra quyền sở hữu
        if (!ticket.getUser().getUsername().equals(username)) {
            return false;
        }

        // Kiểm tra thời gian hủy
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime departureTime = ticket.getTrip().getDepartureDate()
                .atTime(ticket.getTrip().getDepartureTime());

        if (now.plusHours(12).isAfter(departureTime)) {
            throw new IllegalStateException("Chỉ có thể hủy vé trước 12 tiếng so với giờ khởi hành.");
        }

        // Cập nhật trạng thái
        ticket.setStatus(TicketStatus.CANCELLED);
        Seat seat = ticket.getSeat();
        if (seat != null) {
            seat.setStatus(SeatStatus.AVAILABLE);
        }

        ticketRepository.save(ticket);
        return true;
    }

    //Hỗ trợ Staff: Lấy danh sách vé đang chờ duyệt
    @Transactional(readOnly = true)
    public List<Ticket> getPendingTickets() {
        return ticketRepository.findByStatusOrderByBookingTimeDesc(TicketStatus.PENDING);
    }

     //Lấy vé theo ID + kiểm tra quyền sở hữu (dùng cho My Ticket Detail)
    @Transactional(readOnly = true)
    public Optional<Ticket> getTicketByIdForUser(Long ticketId, String username) {
        if (ticketId == null || username == null) {
            return Optional.empty();
        }
        return ticketRepository.findByIdWithDetailsAndUser(ticketId, username);
    }
}