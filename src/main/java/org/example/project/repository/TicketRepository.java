package org.example.project.repository;

import org.example.project.dto.TicketStatus;
import org.example.project.model.Seat;
import org.example.project.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // CORE-07: Xem chi tiết vé + kiểm tra quyền sở hữu
    @Query("""
        SELECT t FROM Ticket t
        JOIN FETCH t.trip tr
        JOIN FETCH tr.bus b
        JOIN FETCH tr.route r
        JOIN FETCH r.fromLocation fl
        JOIN FETCH r.toLocation tl
        JOIN FETCH t.seat s
        JOIN FETCH t.user u
        WHERE t.id = :ticketId 
          AND u.username = :username
        """)
    Optional<Ticket> findByIdWithDetailsAndUser(@Param("ticketId") Long ticketId,
                                                @Param("username") String username);

    // Tìm vé theo mã vé + số điện thoại (dùng cho tra cứu công khai)
    @Query("""
        SELECT t FROM Ticket t
        JOIN FETCH t.trip tr
        JOIN FETCH tr.bus b
        JOIN FETCH tr.route r
        JOIN FETCH r.fromLocation 
        JOIN FETCH r.toLocation 
        JOIN FETCH t.seat 
        WHERE t.ticketCode = :code AND t.phone = :phone
        """)
    Optional<Ticket> findTicketWithDetails(@Param("code") String code,
                                           @Param("phone") String phone);

    // Lấy tất cả vé của một hành khách
    @Query("""
        SELECT t FROM Ticket t
        JOIN FETCH t.trip tr
        JOIN FETCH tr.bus 
        JOIN FETCH tr.route r
        JOIN FETCH r.fromLocation 
        JOIN FETCH r.toLocation 
        JOIN FETCH t.seat 
        WHERE t.user.username = :username
        ORDER BY t.bookingTime DESC
        """)
    List<Ticket> findByUserUsernameOrderByBookingTimeDesc(@Param("username") String username);

    // Lấy vé theo trạng thái (dùng cho Nhân viên)
    List<Ticket> findByStatusOrderByBookingTimeDesc(TicketStatus status);

    // Tìm ghế theo ID có Lock (tránh race condition khi đặt vé)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE s.id = :seatId")
    Optional<Seat> findSeatByIdForUpdate(@Param("seatId") Long seatId);

    //HƯỚNG 4: THỐNG KÊ

    // Doanh thu theo tháng
    @Query("SELECT COALESCE(SUM(t.totalPrice), 0) FROM Ticket t " +
            "WHERE t.status = 'PAID' AND FUNCTION('MONTH', t.bookingTime) = :month " +
            "AND FUNCTION('YEAR', t.bookingTime) = :year")
    Long getRevenueByMonth(@Param("month") int month, @Param("year") int year);

    // Thống kê số lượng vé theo trạng thái
    @Query("SELECT t.status, COUNT(t) FROM Ticket t GROUP BY t.status")
    List<Object[]> getTicketCountByStatus();

    // Top 5 chuyến xe được đặt nhiều nhất
    @Query("""
    SELECT t.trip.id, 
           CONCAT(r.fromLocation.name, ' → ', r.toLocation.name) as routeName,
           t.trip.departureDate,
           t.trip.departureTime,
           b.licensePlate,
           COUNT(t) as ticketCount
    FROM Ticket t
    JOIN t.trip tr
    JOIN tr.route r
    JOIN tr.bus b
    WHERE t.status = 'PAID'
    GROUP BY t.trip.id, r.fromLocation.name, r.toLocation.name, 
             t.trip.departureDate, t.trip.departureTime, b.licensePlate
    ORDER BY COUNT(t) DESC
    LIMIT 5
    """)
    List<Object[]> getTop5BookedTrips();
}