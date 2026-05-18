package org.example.springboot.dto;

import lombok.Data;

@Data
public class CreateSeatRequest {
    private String roomId;
    private String seatNumber;
    private Integer tableNum;
    private String side;
}
