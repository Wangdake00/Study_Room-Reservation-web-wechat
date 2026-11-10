package org.example.springboot.task;

import org.example.springboot.service.CleanupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时任务（FR-06/FR-07/FR-12）
 */
@Component
public class ScheduledTasks {

    @Autowired
    private CleanupService cleanupService;

    /** 每分钟：FR-07 到期提醒（定时触发型，截止前 5 分钟） */
    @Scheduled(fixedRate = 60000)
    public void remindTask() {
        cleanupService.sendCheckinReminders();
    }

    /** 每分钟：FR-06 超时未签到即时判定违规并释放座位 */
    @Scheduled(fixedRate = 60000)
    public void violationTask() {
        cleanupService.markOverdueViolations();
    }

    /** 每分钟：时段结束后自动签退，释放座位（学生未主动签退时兜底） */
    @Scheduled(fixedRate = 60000)
    public void autoCheckoutTask() {
        cleanupService.autoCheckoutExpired();
    }

    /** FR-12 每日 23:30 兜底清理（终态校验与座位释放兜底） */
    @Scheduled(cron = "0 30 23 * * ?")
    public void nightlyCleanup() {
        cleanupService.markOverdueViolations();
        cleanupService.sendCheckinReminders();
        cleanupService.autoCheckoutExpired();
    }
}
