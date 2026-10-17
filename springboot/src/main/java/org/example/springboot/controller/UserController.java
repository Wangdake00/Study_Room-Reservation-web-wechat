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

/**
 * 用户模块控制器 - 处理用户相关的REST API请求
 * 功能包括：注册、登录、用户信息、积分管理、签到等
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    /**
     * 用户数据访问层 - Spring Data JPA自动实现CRUD操作
     */
    @Autowired
    private UserRepository userRepository;

    /**
     * 每日签到数据访问层
     */
    @Autowired
    private DailyCheckInRepository dailyCheckInRepository;

    /**
     * 积分记录数据访问层
     */
    @Autowired
    private PointRecordRepository pointRecordRepository;

    /**
     * JWT工具类 - 用于生成和验证Token
     */
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户注册接口
     * @param request 注册请求（包含username和password）
     * @return 用户信息DTO
     */
    @PostMapping("/register")
    public Result<UserDTO> register(@RequestBody RegisterRequest request) {
        // 1. 检查用户名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            return Result.error("用户名已存在");
        }

        // 2. 创建用户实体
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setRole("USER");           // 默认普通用户角色
        user.setPoints(10);             // 注册赠送10积分

        // 3. 保存用户到数据库
        userRepository.save(user);

        // 4. 记录积分变动
        PointRecord record = new PointRecord();
        record.setUser(user);
        record.setPoints(10);
        record.setType("EARN");
        record.setDescription("注册赠送10积分");
        pointRecordRepository.save(record);

        // 5. 转换为DTO并返回
        UserDTO dto = convertToDTO(user);
        return Result.success(dto);
    }

    /**
     * 用户登录接口
     * @param request 登录请求（包含username和password）
     * @return 包含Token的登录响应
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        // 1. 根据用户名查询用户
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());
        if (userOpt.isEmpty()) {
            return Result.error("用户名或密码错误");
        }

        // 2. 验证密码（注意：实际项目中应使用加密存储和验证）
        User user = userOpt.get();
        if (!user.getPassword().equals(request.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        // 3. 生成JWT Token
        String token = jwtUtil.generateToken(user.getUsername());
        LoginResponse response = new LoginResponse(token, user.getUsername(), user.getRole());
        return Result.success(response);
    }

    /**
     * 用户登出接口
     * JWT无状态认证，服务端无需处理，由前端清除Token即可
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    /**
     * 获取当前用户信息
     * @param request HTTP请求（包含JWT拦截器注入的username）
     * @return 用户信息DTO
     */
    @GetMapping("/info")
    public Result<UserDTO> getInfo(HttpServletRequest request) {
        // 从请求属性中获取用户名（由JwtInterceptor注入）
        String username = (String) request.getAttribute("username");
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        return Result.success(convertToDTO(userOpt.get()));
    }

    /**
     * 获取当前用户积分
     * @param request HTTP请求
     * @return 当前积分值
     */
    @GetMapping("/points")
    public Result<Integer> getPoints(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        return Result.success(userOpt.get().getPoints());
    }

    /**
     * 每日签到接口
     * 用户每日签到可获得2积分奖励
     * @param request HTTP请求
     * @return 签到后的积分余额
     */
    @PostMapping("/checkin")
    public Result<Integer> checkIn(HttpServletRequest request) {
        // 1. 获取当前用户
        String username = (String) request.getAttribute("username");
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }

        User user = userOpt.get();
        java.time.LocalDate today = java.time.LocalDate.now();
        
        // 2. 检查今日是否已签到
        if (dailyCheckInRepository.existsByUsernameAndDate(username, today)) {
            return Result.error("今日已签到，明天再来哦");
        }
        
        // 3. 保存签到记录
        DailyCheckIn dailyCheckIn = new DailyCheckIn();
        dailyCheckIn.setUser(user);
        dailyCheckIn.setDate(today);
        dailyCheckInRepository.save(dailyCheckIn);
        
        // 4. 更新用户积分（+2）
        user.setPoints(user.getPoints() + 2);
        userRepository.save(user);

        // 5. 记录积分变动
        PointRecord record = new PointRecord();
        record.setUser(user);
        record.setPoints(2);
        record.setType("EARN");
        record.setDescription("每日签到奖励");
        pointRecordRepository.save(record);

        return Result.success(user.getPoints());
    }
    
    /**
     * 查询今日是否已签到
     * @param request HTTP请求
     * @return true=已签到，false=未签到
     */
    @GetMapping("/today-checked")
    public Result<Boolean> isTodayCheckedIn(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        java.time.LocalDate today = java.time.LocalDate.now();
        boolean checked = dailyCheckInRepository.existsByUsernameAndDate(username, today);
        return Result.success(checked);
    }

    /**
     * 获取用户列表（管理员功能）
     * @return 用户DTO列表
     */
    @GetMapping("/list")
    public Result<List<UserDTO>> listUsers() {
        List<User> users = userRepository.findAll();
        List<UserDTO> dtoList = users.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    /**
     * 创建用户（管理员功能）
     * @param request 创建用户请求
     * @return 创建的用户DTO
     */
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

    /**
     * 删除用户（管理员功能）
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return Result.error("用户不存在");
        }
        userRepository.deleteById(id);
        return Result.success();
    }
    
    /**
     * 调整用户积分（管理员功能）
     * @param request HTTP请求
     * @param id 目标用户ID
     * @param params 请求参数（包含points字段）
     * @return 调整后的积分余额
     */
    @PostMapping("/{id}/adjust-points")
    public Result<Integer> adjustPoints(HttpServletRequest request, @PathVariable Long id, @RequestBody java.util.Map<String, Object> params) {
        // 1. 验证当前用户是否为管理员
        String currentUsername = (String) request.getAttribute("username");
        Optional<User> adminOpt = userRepository.findByUsername(currentUsername);
        if (adminOpt.isEmpty() || !"ADMIN".equals(adminOpt.get().getRole())) {
            return Result.error("无管理员权限");
        }
        
        // 2. 查找目标用户
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        
        // 3. 调整积分
        User targetUser = userOpt.get();
        Integer pointsChange = (Integer) params.get("points");
        targetUser.setPoints(targetUser.getPoints() + pointsChange);
        userRepository.save(targetUser);

        // 4. 记录积分变动
        PointRecord record = new PointRecord();
        record.setUser(targetUser);
        record.setPoints(pointsChange);
        record.setType(pointsChange > 0 ? "EARN" : "SPEND");
        record.setDescription("管理员调整积分");
        pointRecordRepository.save(record);

        return Result.success(targetUser.getPoints());
    }

    /**
     * 获取用户积分记录
     * @param request HTTP请求
     * @return 积分记录DTO列表
     */
    @GetMapping("/point-records")
    public Result<List<PointRecordDTO>> getPointRecords(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }

        User user = userOpt.get();
        // 根据用户ID查询积分记录，按创建时间降序排列
        List<PointRecord> records = pointRecordRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        
        // 如果没有注册赠送记录，补一条（兼容历史数据）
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

    /**
     * 用户实体转DTO工具方法
     */
    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole());
        dto.setPoints(user.getPoints());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }

    /**
     * 积分记录实体转DTO工具方法
     */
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
