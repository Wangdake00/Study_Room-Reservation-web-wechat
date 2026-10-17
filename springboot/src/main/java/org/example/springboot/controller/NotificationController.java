package org.example.springboot.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.springboot.dto.Result;
import org.example.springboot.entity.Notification;
import org.example.springboot.entity.User;
import org.example.springboot.repository.NotificationRepository;
import org.example.springboot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * 站内消息（FR-07 到期提醒 / FR-16 事件通知）：列表、未读数、已读
 */
@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    private Optional<User> currentUser(HttpServletRequest request) {
        return userRepository.findByUsername((String) request.getAttribute("username"));
    }

    /** 我的消息列表 */
    @GetMapping("/list")
    public Result<List<Notification>> list(HttpServletRequest request) {
        Optional<User> userOpt = currentUser(request);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        return Result.success(notificationRepository.findByUserIdOrderByCreatedAtDesc(userOpt.get().getId()));
    }

    /** 未读消息数（红点） */
    @GetMapping("/unread-count")
    public Result<Long> unreadCount(HttpServletRequest request) {
        Optional<User> userOpt = currentUser(request);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        return Result.success(notificationRepository.countByUserIdAndIsReadFalse(userOpt.get().getId()));
    }

    /** 标记单条已读 */
    @PostMapping("/{id}/read")
    public Result<Void> read(@PathVariable Long id, HttpServletRequest request) {
        Optional<User> userOpt = currentUser(request);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        Optional<Notification> notificationOpt = notificationRepository.findById(id);
        if (notificationOpt.isEmpty() || !notificationOpt.get().getUser().getId().equals(userOpt.get().getId())) {
            return Result.error("消息不存在");
        }
        Notification notification = notificationOpt.get();
        notification.setIsRead(true);
        notificationRepository.save(notification);
        return Result.success();
    }

    /** 全部标记已读 */
    @PostMapping("/read-all")
    public Result<Void> readAll(HttpServletRequest request) {
        Optional<User> userOpt = currentUser(request);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        List<Notification> list = notificationRepository.findByUserIdOrderByCreatedAtDesc(userOpt.get().getId());
        for (Notification n : list) {
            if (!Boolean.TRUE.equals(n.getIsRead())) {
                n.setIsRead(true);
                notificationRepository.save(n);
            }
        }
        return Result.success();
    }
}
