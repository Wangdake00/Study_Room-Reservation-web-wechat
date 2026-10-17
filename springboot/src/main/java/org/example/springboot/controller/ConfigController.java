package org.example.springboot.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.springboot.dto.Result;
import org.example.springboot.entity.AppConfig;
import org.example.springboot.entity.User;
import org.example.springboot.repository.AppConfigRepository;
import org.example.springboot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 系统配置（FR-10 每日限额 / FR-06 签到宽限 / FR-11 限制天数 / FR-14 预警阈值）
 */
@RestController
@RequestMapping("/api/config")
public class ConfigController {

    @Autowired
    private AppConfigRepository appConfigRepository;

    @Autowired
    private UserRepository userRepository;

    private boolean checkAdmin(HttpServletRequest request) {
        Optional<User> userOpt = userRepository.findByUsername((String) request.getAttribute("username"));
        return userOpt.isPresent() && "ADMIN".equals(userOpt.get().getRole());
    }

    @GetMapping("/list")
    public Result<List<AppConfig>> list(HttpServletRequest request) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        return Result.success(appConfigRepository.findAll());
    }

    /** 修改配置项 */
    @PutMapping("/update")
    public Result<AppConfig> update(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        String key = (String) body.get("configKey");
        String value = String.valueOf(body.get("configValue"));
        Optional<AppConfig> configOpt = appConfigRepository.findByConfigKey(key);
        if (configOpt.isEmpty()) {
            return Result.error("配置项不存在");
        }
        try {
            Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return Result.error("配置值必须为整数");
        }
        AppConfig config = configOpt.get();
        config.setConfigValue(value.trim());
        appConfigRepository.save(config);
        return Result.success(config);
    }
}
