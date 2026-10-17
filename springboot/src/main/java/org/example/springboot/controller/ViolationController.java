package org.example.springboot.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.springboot.dto.ProcessViolationRequest;
import org.example.springboot.dto.Result;
import org.example.springboot.dto.ViolationDTO;
import org.example.springboot.entity.User;
import org.example.springboot.entity.ViolationRecord;
import org.example.springboot.repository.AppConfigRepository;
import org.example.springboot.repository.UserRepository;
import org.example.springboot.repository.ViolationRecordRepository;
import org.example.springboot.service.CleanupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 违规记录管理（FR-11 处理措施：警告/限制预约；FR-14 预警）
 */
@RestController
@RequestMapping("/api/violation")
public class ViolationController {

    @Autowired
    private ViolationRecordRepository violationRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppConfigRepository appConfigRepository;

    @Autowired
    private CleanupService cleanupService;

    private boolean checkAdmin(HttpServletRequest request) {
        Optional<User> userOpt = userRepository.findByUsername((String) request.getAttribute("username"));
        return userOpt.isPresent() && "ADMIN".equals(userOpt.get().getRole());
    }

    private Optional<User> currentUser(HttpServletRequest request) {
        return userRepository.findByUsername((String) request.getAttribute("username"));
    }

    /** 管理端：全部违规记录（含用户累计违规次数，用于 FR-14 预警展示） */
    @GetMapping("/list")
    public Result<List<ViolationDTO>> list(HttpServletRequest request) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        List<ViolationDTO> list = violationRecordRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return Result.success(list);
    }

    /** 学生端：我的违规记录 */
    @GetMapping("/mine")
    public Result<List<ViolationDTO>> mine(HttpServletRequest request) {
        Optional<User> userOpt = currentUser(request);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        List<ViolationDTO> list = violationRecordRepository
                .findByUserIdOrderByCreatedAtDesc(userOpt.get().getId()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return Result.success(list);
    }

    /**
     * 处理违规记录（FR-11）：WARN 警告 / RESTRICT 限制预约 N 天
     */
    @PostMapping("/{id}/process")
    public Result<ViolationDTO> process(HttpServletRequest request, @PathVariable Long id,
                                        @RequestBody ProcessViolationRequest body) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        Optional<ViolationRecord> recordOpt = violationRecordRepository.findById(id);
        if (recordOpt.isEmpty()) {
            return Result.error("违规记录不存在");
        }
        ViolationRecord record = recordOpt.get();
        if (!"PENDING".equals(record.getStatus())) {
            return Result.error("该记录已处理");
        }
        User target = record.getUser();

        if ("RESTRICT".equals(body.getAction())) {
            int maxDays = appConfigRepository.findByConfigKey("restrict_max_days")
                    .map(c -> {
                        try {
                            return Integer.parseInt(c.getConfigValue().trim());
                        } catch (NumberFormatException e) {
                            return 7;
                        }
                    })
                    .orElse(7);
            int days = body.getRestrictDays() == null ? 1 : Math.max(1, Math.min(body.getRestrictDays(), maxDays));
            LocalDate until = LocalDate.now().plusDays(days);
            record.setAction("RESTRICT");
            record.setRestrictDays(days);
            record.setRestrictUntil(until);
            target.setRestrictedUntil(until);
            userRepository.save(target);
            cleanupService.notify(target, "违规处理结果",
                    "您的违规行为已处理：限制预约 " + days + " 天（至 " + until + "），期间无法预约。", "VIOLATION");
        } else {
            record.setAction("WARN");
            cleanupService.notify(target, "违规处理结果",
                    "您的违规行为已处理：警告。请遵守预约规则，累计违规将触发限制预约。", "VIOLATION");
        }

        record.setStatus("PROCESSED");
        record.setProcessedAt(java.time.LocalDateTime.now());
        violationRecordRepository.save(record);
        return Result.success(convertToDTO(record));
    }

    private ViolationDTO convertToDTO(ViolationRecord record) {
        ViolationDTO dto = new ViolationDTO();
        dto.setId(record.getId());
        dto.setReservationId(record.getReservationId());
        if (record.getUser() != null) {
            dto.setUsername(record.getUser().getUsername());
            dto.setRealName(record.getUser().getRealName());
            dto.setViolationCount(violationRecordRepository.countByUserId(record.getUser().getId()));
        }
        dto.setType(record.getType());
        dto.setDescription(record.getDescription());
        dto.setAction(record.getAction());
        dto.setRestrictDays(record.getRestrictDays());
        dto.setRestrictUntil(record.getRestrictUntil());
        dto.setStatus(record.getStatus());
        dto.setCreatedAt(record.getCreatedAt());
        dto.setProcessedAt(record.getProcessedAt());
        return dto;
    }
}
