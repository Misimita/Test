package org.example.project.repository;

import org.example.project.dto.TicketStatus;
import org.example.project.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    @Query("""
    SELECT t FROM Ticket t
    JOIN FETCH t.trip tr
    JOIN FETCH tr.bus b
    JOIN FETCH tr.route r
    JOIN FETCH r.fromLocation fl
    JOIN FETCH r.toLocation tl
    JOIN FETCH t.seat s
    WHERE t.ticketCode = :ticketCode 
      AND t.phone = :phone
""")
    Optional<Ticket> findTicketWithDetails(@Param("ticketCode") String ticketCode, @Param("phone") String phone);

    @Query("""
    SELECT t FROM Ticket t
    JOIN FETCH t.trip tr
    JOIN FETCH tr.bus b
    JOIN FETCH tr.route r
    JOIN FETCH r.fromLocation fl
    JOIN FETCH r.toLocation tl
    JOIN FETCH t.seat s
    WHERE t.user.username = :username
    ORDER BY t.bookingTime DESC
""")
    List<Ticket> findByUserUsernameOrderByBookingTimeDesc(@Param("username") String username);

    List<Ticket> findByStatusOrderByBookingTimeDesc(TicketStatus status);
}