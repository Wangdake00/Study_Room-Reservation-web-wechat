package org.example.springboot.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReservationDTO {
    private Long id;
    private String roomName;
    private LocalDate date;
    private String time;
    private String seatNumber;
    private String status;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private Boolean violation;
    private String username;
    private LocalDateTime createdAt;
}
