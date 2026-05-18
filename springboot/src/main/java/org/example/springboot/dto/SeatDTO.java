package org.example.springboot.dto;

import lombok.Data;

@Data
public class SeatDTO {
    private Long id;
    private String seatNumber;
    private Integer tableNum;
    private String side;
    private Boolean enabled;
    private String roomId;
}
