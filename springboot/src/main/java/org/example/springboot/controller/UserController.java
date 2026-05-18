package org.example.springboot.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.springboot.dto.*;
import org.example.springboot.entity.DailyCheckIn;
import org.example.springboot.entity.PointRecord;
import org.example.springboot.entity.User;
import org.example.springboot.repository.DailyCheckInRepository;
import org.example.springboot.repository.PointRecordRepository;
import org.example.springboot.repository.UserRepository;
import org.example.springboot.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DailyCheckInRepository dailyCheckInRepository;

    @Autowired
    private PointRecordRepository pointRecordRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public Result<UserDTO> register(@RequestBody RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            return Result.error("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setRole("USER");
        user.setPoints(10);

        userRepository.save(user);

        PointRecord record = new PointRecord();
        record.setUser(user);
        record.setPoints(10);
        record.setType("EARN");
        record.setDescription("注册赠送10积分");
        pointRecordRepository.save(record);

        UserDTO dto = convertToDTO(user);
        return Result.success(dto);
    }

    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginRequest request) {
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());
        if (userOpt.isEmpty()) {
            return Result.error("用户名或密码错误");
        }

        User user = userOpt.get();
        if (!user.getPassword().equals(request.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getUsername());
        return Result.success(token);
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    @GetMapping("/info")
    public Result<UserDTO> getInfo(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        return Result.success(convertToDTO(userOpt.get()));
    }

    @GetMapping("/points")
    public Result<Integer> getPoints(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        return Result.success(userOpt.get().getPoints());
    }

    @PostMapping("/checkin")
    public Result<Integer> checkIn(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }

        User user = userOpt.get();
        java.time.LocalDate today = java.time.LocalDate.now();
        
        if (dailyCheckInRepository.existsByUsernameAndDate(username, today)) {
            return Result.error("今日已签到，明天再来哦");
        }
        
        DailyCheckIn dailyCheckIn = new DailyCheckIn();
        dailyCheckIn.setUser(user);
        dailyCheckIn.setDate(today);
        dailyCheckInRepository.save(dailyCheckIn);
        
        user.setPoints(user.getPoints() + 2);
        userRepository.save(user);

        PointRecord record = new PointRecord();
        record.setUser(user);
        record.setPoints(2);
        record.setType("EARN");
        record.setDescription("每日签到奖励");
        pointRecordRepository.save(record);

        return Result.success(user.getPoints());
    }
    
    @GetMapping("/today-checked")
    public Result<Boolean> isTodayCheckedIn(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        java.time.LocalDate today = java.time.LocalDate.now();
        boolean checked = dailyCheckInRepository.existsByUsernameAndDate(username, today);
        return Result.success(checked);
    }

    @GetMapping("/list")
    public Result<List<UserDTO>> listUsers() {
        List<User> users = userRepository.findAll();
        List<UserDTO> dtoList = users.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    @PostMapping("/create")
    public Result<UserDTO> createUser(@RequestBody CreateUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            return Result.error("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setRole(request.getRole() != null ? request.getRole() : "USER");
        user.setPoints(10);

        userRepository.save(user);

        return Result.success(convertToDTO(user));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return Result.error("用户不存在");
        }
        userRepository.deleteById(id);
        return Result.success();
    }
    
    @PostMapping("/{id}/adjust-points")
    public Result<Integer> adjustPoints(HttpServletRequest request, @PathVariable Long id, @RequestBody java.util.Map<String, Object> params) {
        String currentUsername = (String) request.getAttribute("username");
        Optional<User> adminOpt = userRepository.findByUsername(currentUsername);
        if (adminOpt.isEmpty() || !"ADMIN".equals(adminOpt.get().getRole())) {
            return Result.error("无管理员权限");
        }
        
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        
        User targetUser = userOpt.get();
        Integer pointsChange = (Integer) params.get("points");
        targetUser.setPoints(targetUser.getPoints() + pointsChange);
        userRepository.save(targetUser);

        PointRecord record = new PointRecord();
        record.setUser(targetUser);
        record.setPoints(pointsChange);
        record.setType(pointsChange > 0 ? "EARN" : "SPEND");
        record.setDescription("管理员调整积分");
        pointRecordRepository.save(record);

        return Result.success(targetUser.getPoints());
    }

    @GetMapping("/point-records")
    public Result<List<PointRecordDTO>> getPointRecords(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }

        User user = userOpt.get();
        List<PointRecord> records = pointRecordRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        
        boolean hasRegisterRecord = records.stream()
                .anyMatch(r -> "注册赠送10积分".equals(r.getDescription()));
        
        if (!hasRegisterRecord) {
            PointRecord registerRecord = new PointRecord();
            registerRecord.setUser(user);
            registerRecord.setPoints(10);
            registerRecord.setType("EARN");
            registerRecord.setDescription("注册赠送10积分");
            registerRecord.setCreatedAt(user.getCreatedAt());
            pointRecordRepository.save(registerRecord);
            records.add(0, registerRecord);
        }

        List<PointRecordDTO> dtoList = records.stream()
                .map(this::convertToPointRecordDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole());
        dto.setPoints(user.getPoints());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }

    private PointRecordDTO convertToPointRecordDTO(PointRecord record) {
        PointRecordDTO dto = new PointRecordDTO();
        dto.setId(record.getId());
        dto.setPoints(record.getPoints());
        dto.setType(record.getType());
        dto.setDescription(record.getDescription());
        dto.setCreatedAt(record.getCreatedAt());
        return dto;
    }
}
