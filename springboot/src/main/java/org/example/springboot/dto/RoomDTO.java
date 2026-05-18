package org.example.springboot.dto;

import lombok.Data;

@Data
public class RoomDTO {
    private String id;
    private String name;
    private Integer totalSeats;
    private String description;
}
