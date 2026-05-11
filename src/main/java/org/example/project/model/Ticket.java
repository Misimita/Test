package org.example.project.model;

import jakarta.persistence.*;
import lombok.*;
import org.example.project.dto.TicketStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "passenger_name", nullable = false)
    private String passengerName;

    @Column(name = "passenger_phone", nullable = false)
    private String phone;

    @Column(name = "email")
    private String email;

    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)  // ← SỬA Ở ĐÂY
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    private TicketStatus status = TicketStatus.PENDING;

    private LocalDateTime bookingTime;

    @Column(name = "ticket_code", nullable = false, unique = true)
    private String ticketCode;
}