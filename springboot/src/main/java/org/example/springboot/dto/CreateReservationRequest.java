package org.example.springboot.dto;

import lombok.Data;

/** 创建预约请求（FR-03）：选择房间、座位、时段、日期 */
@Data
public class CreateReservationRequest {
    private String roomId;
    /** 座位主键 ID 或座位号（前端座位图直接传座位号，如 "A01"，均可识别） */
    private String seatId;
    /** 座位号（备用字段，与 seatId 二选一） */
    private String seatNumber;
    private Long slotId;
    private String date;
}
