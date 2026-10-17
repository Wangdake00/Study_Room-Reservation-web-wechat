package org.example.springboot.dto;

import lombok.Data;

/** 违规处理请求（FR-11）：action=WARN 警告 / RESTRICT 限制预约N天 */
@Data
public class ProcessViolationRequest {
    private String action;
    private Integer restrictDays;
}
