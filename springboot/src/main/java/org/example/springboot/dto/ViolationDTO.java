package org.example.springboot.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ViolationDTO {
    private Long id;
    private Long reservationId;
    private String username;
    private String realName;
    /** NO_SHOW(超时未签到) / OCCUPY(恶意占座) */
    private String type;
    private String description;
    /** WARN / RESTRICT */
    private String action;
    private Integer restrictDays;
    private LocalDate restrictUntil;
    /** PENDING / PROCESSED */
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime processedAt;
    /** 该用户累计违规次数（FR-14 预警展示用） */
    private Long violationCount;
}
