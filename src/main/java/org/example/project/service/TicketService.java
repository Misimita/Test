package org.example.project.service;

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
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    //CORE-07: XEM CHI TIẾT VÉ
    @Transactional(readOnly = true)
    public Optional<Ticket> getTicketDetail(String ticketCode, String phone) {
        return ticketRepository.findTicketWithDetails(ticketCode.trim(), phone.trim());
    }

    //CORE-09: LẤY DANH SÁCH VÉ CỦA USER
    @Transactional(readOnly = true)
    public List<Ticket> getTicketsByUsername(String username) {
        return ticketRepository.findByUserUsernameOrderByBookingTimeDesc(username);
    }

    //CORE-08: DUYỆT VÉ (STAFF)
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

    // CORE-09: HỦY VÉ (PASSENGER)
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

        // Kiểm tra thời gian hủy (phải trước 12 tiếng)
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime departureTime = ticket.getTrip().getDepartureDate()
                .atTime(ticket.getTrip().getDepartureTime());

        if (now.plusHours(12).isAfter(departureTime)) {
            throw new IllegalStateException("Chỉ có thể hủy vé trước 12 tiếng so với giờ khởi hành.");
        }

        // Cập nhật trạng thái vé
        ticket.setStatus(TicketStatus.CANCELLED);

        // Giải phóng ghế
        Seat seat = ticket.getSeat();
        seat.setStatus(SeatStatus.AVAILABLE);

        ticketRepository.save(ticket);

        return true;
    }

    //HỖ TRỢ STAFF
    @Transactional(readOnly = true)
    public List<Ticket> getPendingTickets() {
        return ticketRepository.findByStatusOrderByBookingTimeDesc(TicketStatus.PENDING);
    }
}