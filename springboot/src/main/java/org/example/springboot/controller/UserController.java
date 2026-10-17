package org.example.springboot.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.springboot.dto.LoginRequest;
import org.example.springboot.dto.LoginResponse;
import org.example.springboot.dto.Result;
import org.example.springboot.dto.UserDTO;
import org.example.springboot.entity.User;
import org.example.springboot.repository.UserRepository;
import org.example.springboot.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * 用户模块控制器（FR-01：学号+密码登录，账号由管理端导入，不开放自助注册）
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 学号+密码登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());
        if (userOpt.isEmpty()) {
            return Result.error("学号或密码错误");
        }
        User user = userOpt.get();
        if (!user.getPassword().equals(request.getPassword())) {
            return Result.error("学号或密码错误");
        }
        String token = jwtUtil.generateToken(user.getUsername());
        return Result.success(new LoginResponse(token, user.getUsername(), user.getRole()));
    }

    /**
     * 登出（JWT 无状态，前端清除 Token 即可）
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    /**
     * 当前用户信息
     */
    @GetMapping("/info")
    public Result<UserDTO> getInfo(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        User user = userOpt.get();
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRealName(user.getRealName());
        dto.setRole(user.getRole());
        dto.setRestrictedUntil(user.getRestrictedUntil());
        dto.setCreatedAt(user.getCreatedAt());
        return Result.success(dto);
    }
}
