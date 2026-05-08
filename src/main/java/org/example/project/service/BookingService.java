package org.example.project.service;

import org.example.project.dto.BookingRequest;
import org.example.project.dto.SeatStatus;
import org.example.project.dto.TicketStatus;
import org.example.project.model.Seat;
import org.example.project.model.Ticket;
import org.example.project.model.Trip;
import org.example.project.repository.SeatRepository;
import org.example.project.repository.TicketRepository;
import org.example.project.repository.TripRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class BookingService {

    private final TicketRepository ticketRepository;
    private final SeatRepository seatRepository;
    private final TripRepository tripRepository;

    public BookingService(TicketRepository ticketRepository,
                          SeatRepository seatRepository,
                          TripRepository tripRepository) {
        this.ticketRepository = ticketRepository;
        this.seatRepository = seatRepository;
        this.tripRepository = tripRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public Ticket bookTicket(BookingRequest request) {
        // Lock ghế để tránh race condition
        Seat seat = seatRepository.findByIdForUpdate(request.getSeatId())
                .orElseThrow(() -> new RuntimeException("Ghế không tồn tại"));

        if (seat.getStatus() != SeatStatus.AVAILABLE) {
            throw new RuntimeException("Ghế này đã có người đặt hoặc đang giữ chỗ!");
        }

        Trip trip = tripRepository.findById(request.getTripId())
                .orElseThrow(() -> new RuntimeException("Chuyến xe không tồn tại"));

        // Cập nhật trạng thái ghế
        seat.setStatus(SeatStatus.PENDING);
        seatRepository.save(seat);

        // Tạo vé
        Ticket ticket = new Ticket();
        ticket.setTrip(trip);
        ticket.setSeat(seat);
        ticket.setPassengerName(request.getPassengerName());
        ticket.setPhone(request.getPhone());
        ticket.setEmail(request.getEmail());
        ticket.setTotalPrice(trip.getPrice());
        ticket.setStatus(TicketStatus.PENDING);
        ticket.setBookingTime(LocalDateTime.now());
        ticket.setTicketCode("TICKET-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        return ticketRepository.save(ticket);
    }
}