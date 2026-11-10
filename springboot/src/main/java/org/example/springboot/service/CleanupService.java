package org.example.springboot.service;

import org.example.springboot.entity.Notification;
import org.example.springboot.entity.Reservation;
import org.example.springboot.entity.User;
import org.example.springboot.entity.ViolationRecord;
import org.example.springboot.repository.AppConfigRepository;
import org.example.springboot.repository.NotificationRepository;
import org.example.springboot.repository.ReservationRepository;
import org.example.springboot.repository.ViolationRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 清理与通知服务（FR-06/FR-07/FR-12/FR-14 共用逻辑）
 * 供定时任务、签到接口、管理员手动清理复用
 */
@Service
public class CleanupService {

    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private ViolationRecordRepository violationRecordRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AppConfigRepository appConfigRepository;

    public int configInt(String key, int def) {
        return appConfigRepository.findByConfigKey(key)
                .map(c -> {
                    try {
                        return Integer.parseInt(c.getConfigValue().trim());
                    } catch (NumberFormatException e) {
                        return def;
                    }
                })
                .orElse(def);
    }

    /**
     * 自动签退：时段已结束但学生未主动签退的预约，自动置为已签退并释放座位
     * 判定条件：状态为 checked_in 且（预约日期 + 时段结束时间）早于当前时刻
     */
    @Transactional
    public int autoCheckoutExpired() {
        LocalDateTime now = LocalDateTime.now();
        List<Reservation> list = reservationRepository.findByStatus("checked_in");
        int count = 0;
        for (Reservation r : list) {
            if (r.getSlot() == null) {
                continue;
            }
            LocalDateTime slotEnd = r.getDate().atTime(r.getSlot().getEndTime());
            if (now.isAfter(slotEnd)) {
                r.setStatus("checked_out");
                r.setCheckOutTime(now);
                reservationRepository.save(r);
                count++;
            }
        }
        return count;
    }

    /** FR-07 到期提醒：签到截止前 5 分钟推送站内提醒（定时触发，仅一次） */
    @Transactional
    public int sendCheckinReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Reservation> list = reservationRepository
                .findByStatusAndRemindSentFalseAndCheckinDeadlineBetween("confirmed", now, now.plusMinutes(5));
        for (Reservation r : list) {
            notify(r.getUser(), "签到提醒",
                    "您预约的 " + r.getRoom().getName() + " " + r.getSeat().getSeatNumber()
                            + " 号座位将于 " + r.getCheckinDeadline().format(HHMM)
                            + " 前停止签到，请尽快扫码签到入座。",
                    "CHECKIN_REMIND");
            r.setRemindSent(true);
            reservationRepository.save(r);
        }
        return list.size();
    }

    /** FR-06 超时未签到：标记违规并释放座位 + FR-14 预警检查 */
    @Transactional
    public int markOverdueViolations() {
        LocalDateTime now = LocalDateTime.now();
        List<Reservation> list = reservationRepository.findByStatusAndCheckinDeadlineBefore("confirmed", now);
        for (Reservation r : list) {
            r.setStatus("violated");
            reservationRepository.save(r);
            createViolation(r.getUser(), r.getId(), "NO_SHOW",
                    "预约 " + r.getDate() + " " + r.getTimeRange() + " 超过签到截止时间未签到");
        }
        return list.size();
    }

    /** 违规落库 + 站内通知 + FR-14 恶意占座预警（累计违规达到阈值） */
    public void createViolation(User user, Long reservationId, String type, String description) {
        ViolationRecord vr = new ViolationRecord();
        vr.setUser(user);
        vr.setReservationId(reservationId);
        vr.setType(type);
        vr.setDescription(description);
        vr.setAction("WARN");
        vr.setStatus("PENDING");
        violationRecordRepository.save(vr);

        notify(user, "违规通知", description + "，已记入违规记录，请等待管理员处理。", "VIOLATION");

        long count = violationRecordRepository.countByUserId(user.getId());
        int threshold = configInt("occupy_alert_threshold", 3);
        if (count == threshold) {
            notify(user, "违规预警",
                    "您已累计 " + count + " 次违规，达到预警阈值，再次违规将被限制预约。", "SYSTEM");
        }
    }

    /** 发送站内消息（FR-16） */
    public void notify(User user, String title, String content, String type) {
        Notification n = new Notification();
        n.setUser(user);
        n.setTitle(title);
        n.setContent(content);
        n.setType(type);
        notificationRepository.save(n);
    }
}
