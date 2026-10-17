package org.example.springboot.dto;

import lombok.Data;

import java.util.List;

/** 座位批量导入请求（FR-08） */
@Data
public class BatchSeatRequest {
    private String roomId;
    private List<SeatItem> seats;

    @Data
    public static class SeatItem {
        private String seatNumber;
        private Integer tableNum;
        private String side;
    }
}
