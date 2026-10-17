package org.example.springboot.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PointRecordDTO {
    private Long id;
    private Long userId;
    private String username;
    private Integer points;
    private String type;
    private String description;
    private LocalDateTime createdAt;
}
