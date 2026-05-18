package org.example.springboot.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private String role;
    private Integer points;
    private LocalDateTime createdAt;
}
