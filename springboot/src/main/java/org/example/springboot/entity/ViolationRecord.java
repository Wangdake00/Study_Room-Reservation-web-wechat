package org.example.springboot.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 违规记录（FR-11 / FR-14）
 * type: NO_SHOW(超时未签到) / OCCUPY(恶意占座)
 * action: WARN(警告) / RESTRICT(限制预约N天)
 * status: PENDING(待处理) / PROCESSED(已处理)
 */
@Entity
@Table(name = "violation_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ViolationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "reservation_id")
    private Long reservationId;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String action = "WARN";

    @Column(name = "restrict_days")
    private Integer restrictDays;

    @Column(name = "restrict_until")
    private LocalDate restrictUntil;

    @Column(nullable = false)
    private String status = "PENDING";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
