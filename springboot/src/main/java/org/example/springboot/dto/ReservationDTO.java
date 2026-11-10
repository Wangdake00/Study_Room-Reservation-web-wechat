package org.example.springboot.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReservationDTO {
    private Long id;
    private String roomId;
    private String roomName;
    private String seatNumber;
    private LocalDate date;
    private String timeRange;
    private Long slotId;
    /** confirmed(待签到)/checked_in(已签到)/checked_out(已签退)/cancelled(已取消)/violated(已违规) */
    private String status;
    private LocalDateTime checkinDeadline;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private String username;
    private String realName;
    private LocalDateTime createdAt;
}
