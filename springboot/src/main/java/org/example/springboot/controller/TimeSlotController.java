package org.example.springboot.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.springboot.dto.Result;
import org.example.springboot.entity.TimeSlot;
import org.example.springboot.entity.User;
import org.example.springboot.repository.TimeSlotRepository;
import org.example.springboot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 可预约时段管理（FR-09）：管理端配置时段，学生端获取启用时段
 */
@RestController
@RequestMapping("/api/slot")
public class TimeSlotController {

    @Autowired
    private TimeSlotRepository timeSlotRepository;

    @Autowired
    private UserRepository userRepository;

    private boolean checkAdmin(HttpServletRequest request) {
        Optional<User> userOpt = userRepository.findByUsername((String) request.getAttribute("username"));
        return userOpt.isPresent() && "ADMIN".equals(userOpt.get().getRole());
    }

    /** 学生端：启用时段列表 */
    @GetMapping("/enabled")
    public Result<List<TimeSlot>> enabled() {
        return Result.success(timeSlotRepository.findByEnabledTrueOrderByStartTimeAsc());
    }

    /** 管理端：全部时段 */
    @GetMapping("/list")
    public Result<List<TimeSlot>> list(HttpServletRequest request) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        return Result.success(timeSlotRepository.findAll(Sort.by("startTime")));
    }

    /** 新增时段，时间格式 HH:mm */
    @PostMapping("/create")
    public Result<TimeSlot> create(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        try {
            TimeSlot slot = new TimeSlot();
            slot.setSlotName((String) body.get("slotName"));
            slot.setStartTime(LocalTime.parse(String.valueOf(body.get("startTime"))));
            slot.setEndTime(LocalTime.parse(String.valueOf(body.get("endTime"))));
            slot.setEnabled(true);
            timeSlotRepository.save(slot);
            return Result.success(slot);
        } catch (Exception e) {
            return Result.error("时段格式错误，时间请使用 HH:mm 格式");
        }
    }

    /** 更新时段 */
    @PutMapping("/{id}")
    public Result<TimeSlot> update(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String, Object> body) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        Optional<TimeSlot> slotOpt = timeSlotRepository.findById(id);
        if (slotOpt.isEmpty()) {
            return Result.error("时段不存在");
        }
        try {
            TimeSlot slot = slotOpt.get();
            if (body.get("slotName") != null) {
                slot.setSlotName((String) body.get("slotName"));
            }
            if (body.get("startTime") != null) {
                slot.setStartTime(LocalTime.parse(String.valueOf(body.get("startTime"))));
            }
            if (body.get("endTime") != null) {
                slot.setEndTime(LocalTime.parse(String.valueOf(body.get("endTime"))));
            }
            timeSlotRepository.save(slot);
            return Result.success(slot);
        } catch (Exception e) {
            return Result.error("时段格式错误，时间请使用 HH:mm 格式");
        }
    }

    /** 启用/停用时段 */
    @PutMapping("/{id}/toggle")
    public Result<TimeSlot> toggle(HttpServletRequest request, @PathVariable Long id) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        Optional<TimeSlot> slotOpt = timeSlotRepository.findById(id);
        if (slotOpt.isEmpty()) {
            return Result.error("时段不存在");
        }
        TimeSlot slot = slotOpt.get();
        slot.setEnabled(!slot.getEnabled());
        timeSlotRepository.save(slot);
        return Result.success(slot);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        if (!timeSlotRepository.existsById(id)) {
            return Result.error("时段不存在");
        }
        timeSlotRepository.deleteById(id);
        return Result.success();
    }
}
