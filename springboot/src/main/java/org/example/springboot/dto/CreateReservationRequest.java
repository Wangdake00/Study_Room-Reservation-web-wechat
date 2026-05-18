package org.example.springboot.dto;

import lombok.Data;

import java.util.List;

@Data
public class CreateReservationRequest {
    private String roomId;
    private String roomName;
    private String date;
    private List<String> times;
    private String seatNumber;
    private Long seatId;
}
