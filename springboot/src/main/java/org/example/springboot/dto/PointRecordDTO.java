package org.example.springboot.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PointRecordDTO {
    private Long id;
    private Integer points;
    private String type;
    private String description;
    private LocalDateTime createdAt;
}