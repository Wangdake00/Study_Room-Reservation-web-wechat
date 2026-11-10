package org.example.springboot.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Column(nullable = false)
    private LocalDate date;

    /** 预约时段（FR-09），关联 time_slots 表 */
    @ManyToOne
    @JoinColumn(name = "slot_id")
    private TimeSlot slot;

    /** 时段文本快照，创建预约时从时段表冗余写入 */
    @Column(nullable = false)
    private String timeRange;

    /**
     * 状态：confirmed(待签到) / checked_in(已签到) / checked_out(已签退)
     *      / cancelled(已取消) / violated(已违规)
     */
    @Column(nullable = false)
    private String status;

    /** 签到截止时刻 = 预约日期 + 时段开始 + 宽限分钟（FR-06） */
    @Column(name = "checkin_deadline")
    private LocalDateTime checkinDeadline;

    @Column(name = "check_in_time")
    private LocalDateTime checkInTime;

    @Column(name = "check_out_time")
    private LocalDateTime checkOutTime;

    /** 到期提醒是否已发送（FR-07），避免重复推送 */
    @Column(name = "remind_sent", nullable = false)
    private Boolean remindSent = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
