package org.example.springboot.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class UserDTO {
    private Long id;
    /** 学号 */
    private String username;
    private String realName;
    private String role;
    /** 违规限制预约截止日期，空表示未受限 */
    private LocalDate restrictedUntil;
    private LocalDateTime createdAt;
}
