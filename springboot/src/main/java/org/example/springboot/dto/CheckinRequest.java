package org.example.springboot.dto;

import lombok.Data;

/** 扫码签到请求（FR-06）：二维码内容为房间与座位标识 */
@Data
public class CheckinRequest {
    private String roomId;
    private String seatNumber;
}
