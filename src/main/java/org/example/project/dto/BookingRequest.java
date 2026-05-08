package org.example.project.dto;

import lombok.Data;

@Data
public class BookingRequest {
    private Long tripId;
    private Long seatId;
    private String passengerName;
    private String phone;
    private String email;
}