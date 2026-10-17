package org.example.springboot.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.springboot.dto.*;
import org.example.springboot.entity.PointRecord;
import org.example.springboot.entity.Reservation;
import org.example.springboot.entity.Room;
import org.example.springboot.entity.Seat;
import org.example.springboot.entity.User;
import org.example.springboot.repository.PointRecordRepository;
import org.example.springboot.repository.ReservationRepository;
import org.example.springboot.repository.RoomRepository;
import org.example.springboot.repository.SeatRepository;
import org.example.springboot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 管理员模块控制器 - 处理后台管理相关的REST API请求
 * 核心功能：数据看板、用户管理、自习室管理、座位管理、预约管理、积分管理
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    /**
     * 用户数据访问层
     */
    @Autowired
    private UserRepository userRepository;

    /**
     * 自习室数据访问层
     */
    @Autowired
    private RoomRepository roomRepository;

    /**
     * 座位数据访问层
     */
    @Autowired
    private SeatRepository seatRepository;

    /**
     * 预约数据访问层
     */
    @Autowired
    private ReservationRepository reservationRepository;

    /**
     * 积分记录数据访问层
     */
    @Autowired
    private PointRecordRepository pointRecordRepository;

    /**
     * 管理员权限校验方法
     * 检查当前请求的用户是否为管理员角色
     *
     * @param request HTTP请求
     * @return true=是管理员，false=不是管理员
     */
    private boolean checkAdmin(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        Optional<User> userOpt = userRepository.findByUsername(username);
        return userOpt.isPresent() && "ADMIN".equals(userOpt.get().getRole());
    }

    /**
     * 获取管理后台数据看板
     * 展示系统核心数据的统计信息
     *
     * @param request HTTP请求
     * @return 包含用户数、自习室数、座位数、预约数的统计对象
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard(HttpServletRequest request) {
        // ========== Step 1: 权限校验 ==========
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        // ========== Step 2: 统计各项数据 ==========
        Map<String, Object> data = new HashMap<>();
        long userCount = userRepository.count();           // 用户总数
        long roomCount = roomRepository.count();          // 自习室总数
        long seatCount = seatRepository.count();          // 座位总数
        long reservationCount = reservationRepository.count();  // 预约总数

        // ========== Step 3: 组装统计数据 ==========
        data.put("userCount", userCount);
        data.put("roomCount", roomCount);
        data.put("seatCount", seatCount);
        data.put("reservationCount", reservationCount);

        return Result.success(data);
    }

    // ==================== 用户管理模块 ====================

    /**
     * 获取所有用户列表
     *
     * @param request HTTP请求
     * @return 所有用户的DTO列表
     */
    @GetMapping("/users")
    public Result<List<UserDTO>> getAllUsers(HttpServletRequest request) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        // 查询所有用户并转换为DTO
        List<User> users = userRepository.findAll();
        List<UserDTO> dtoList = users.stream()
                .map(this::convertToUserDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    /**
     * 管理员手动创建用户
     *
     * @param request           HTTP请求
     * @param createUserRequest 创建用户请求（包含username、password、role）
     * @return 创建的用户DTO
     */
    @PostMapping("/users")
    public Result<UserDTO> createUser(HttpServletRequest request, @RequestBody CreateUserRequest createUserRequest) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        // 检查用户名是否已存在
        if (userRepository.existsByUsername(createUserRequest.getUsername())) {
            return Result.error("用户名已存在");
        }

        // 创建用户实体
        User user = new User();
        user.setUsername(createUserRequest.getUsername());
        user.setPassword(createUserRequest.getPassword());
        // 设置角色，默认普通用户
        user.setRole(createUserRequest.getRole() != null ? createUserRequest.getRole() : "USER");
        // 新用户初始积分10
        user.setPoints(10);

        userRepository.save(user);
        return Result.success(convertToUserDTO(user));
    }

    /**
     * 删除用户
     *
     * @param request HTTP请求
     * @param id     要删除的用户ID
     * @return 操作结果
     */
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(HttpServletRequest request, @PathVariable Long id) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        // 检查用户是否存在
        if (!userRepository.existsById(id)) {
            return Result.error("用户不存在");
        }

        userRepository.deleteById(id);
        return Result.success();
    }

    /**
     * 管理员手动调整用户积分
     * 可增可减，用于处理用户投诉或特殊奖励
     *
     * @param request HTTP请求
     * @param id     目标用户ID
     * @param params 请求参数（包含points字段，正数增加，负数减少）
     * @return 调整后的积分余额
     */
    @PostMapping("/users/{id}/adjust-points")
    public Result<Integer> adjustPoints(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String, Object> params) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        // 查询目标用户
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }

        // 调整积分
        User targetUser = userOpt.get();
        Integer pointsChange = (Integer) params.get("points");
        targetUser.setPoints(targetUser.getPoints() + pointsChange);
        userRepository.save(targetUser);

        return Result.success(targetUser.getPoints());
    }

    // ==================== 预约管理模块 ====================

    /**
     * 获取所有预约记录
     *
     * @param request HTTP请求
     * @return 所有预约的DTO列表
     */
    @GetMapping("/reservations")
    public Result<List<ReservationDTO>> getAllReservations(HttpServletRequest request) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        // 查询所有预约
        List<Reservation> reservations = reservationRepository.findAll();
        List<ReservationDTO> dtoList = reservations.stream()
                .map(this::convertToReservationDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    /**
     * 删除预约记录
     *
     * @param request HTTP请求
     * @param id     要删除的预约ID
     * @return 操作结果
     */
    @DeleteMapping("/reservations/{id}")
    public Result<Void> deleteReservation(HttpServletRequest request, @PathVariable Long id) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        // 检查预约是否存在
        if (!reservationRepository.existsById(id)) {
            return Result.error("预约不存在");
        }

        reservationRepository.deleteById(id);
        return Result.success();
    }

    // ==================== 自习室管理模块 ====================

    /**
     * 获取所有自习室列表
     *
     * @param request HTTP请求
     * @return 所有自习室的DTO列表
     */
    @GetMapping("/rooms")
    public Result<List<RoomDTO>> getAllRooms(HttpServletRequest request) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        List<Room> rooms = roomRepository.findAll();
        List<RoomDTO> dtoList = rooms.stream()
                .map(this::convertToRoomDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    /**
     * 创建自习室
     *
     * @param request HTTP请求
     * @param dto     自习室信息（包含id、name、totalSeats、description）
     * @return 创建的自习室DTO
     */
    @PostMapping("/rooms")
    public Result<RoomDTO> createRoom(HttpServletRequest request, @RequestBody RoomDTO dto) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        // 创建自习室实体
        Room room = new Room();
        room.setRoomId(dto.getId());
        room.setName(dto.getName());
        room.setTotalSeats(dto.getTotalSeats());
        room.setDescription(dto.getDescription());

        roomRepository.save(room);
        return Result.success(convertToRoomDTO(room));
    }

    /**
     * 更新自习室信息
     *
     * @param request HTTP请求
     * @param id     自习室ID
     * @param dto     更新后的自习室信息
     * @return 更新后的自习室DTO
     */
    @PutMapping("/rooms/{id}")
    public Result<RoomDTO> updateRoom(HttpServletRequest request, @PathVariable Long id, @RequestBody RoomDTO dto) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        // 查询自习室
        Optional<Room> roomOpt = roomRepository.findById(id);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }

        // 更新自习室信息
        Room room = roomOpt.get();
        room.setName(dto.getName());
        room.setTotalSeats(dto.getTotalSeats());
        room.setDescription(dto.getDescription());

        roomRepository.save(room);
        return Result.success(convertToRoomDTO(room));
    }

    /**
     * 删除自习室
     *
     * @param request HTTP请求
     * @param id     自习室ID
     * @return 操作结果
     */
    @DeleteMapping("/rooms/{id}")
    public Result<Void> deleteRoom(HttpServletRequest request, @PathVariable Long id) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        // 检查自习室是否存在
        if (!roomRepository.existsById(id)) {
            return Result.error("自习室不存在");
        }

        roomRepository.deleteById(id);
        return Result.success();
    }

    // ==================== 座位管理模块 ====================

    /**
     * 获取所有座位列表
     * 可按自习室ID筛选
     *
     * @param request HTTP请求
     * @param roomId  可选参数：自习室ID
     * @return 座位DTO列表
     */
    @GetMapping("/seats")
    public Result<List<SeatDTO>> getAllSeats(HttpServletRequest request, @RequestParam(required = false) String roomId) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        List<Seat> seats;
        if (roomId != null) {
            // 按自习室筛选座位
            Optional<Room> roomOpt = roomRepository.findByRoomId(roomId);
            if (roomOpt.isEmpty()) {
                return Result.error("自习室不存在");
            }
            seats = seatRepository.findByRoomWithRoom(roomOpt.get());
        } else {
            // 获取所有座位
            seats = seatRepository.findAllWithRoom();
        }

        List<SeatDTO> dtoList = seats.stream()
                .map(this::convertToSeatDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    /**
     * 创建座位
     *
     * @param request      HTTP请求
     * @param requestBody 座位信息（包含roomId、seatNumber、tableNum、side）
     * @return 创建的座位DTO
     */
    @PostMapping("/seats")
    public Result<SeatDTO> createSeat(HttpServletRequest request, @RequestBody CreateSeatRequest requestBody) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        // 查询自习室
        Optional<Room> roomOpt = roomRepository.findByRoomId(requestBody.getRoomId());
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }

        // 创建座位实体
        Seat seat = new Seat();
        seat.setSeatNumber(requestBody.getSeatNumber());
        seat.setRoom(roomOpt.get());
        seat.setTableNum(requestBody.getTableNum());
        seat.setSide(requestBody.getSide());
        seat.setEnabled(true);  // 默认启用

        seatRepository.save(seat);
        return Result.success(convertToSeatDTO(seat));
    }

    /**
     * 删除座位
     *
     * @param request HTTP请求
     * @param id     座位ID
     * @return 操作结果
     */
    @DeleteMapping("/seats/{id}")
    public Result<Void> deleteSeat(HttpServletRequest request, @PathVariable Long id) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        // 检查座位是否存在
        if (!seatRepository.existsById(id)) {
            return Result.error("座位不存在");
        }

        seatRepository.deleteById(id);
        return Result.success();
    }

    /**
     * 切换座位启用/禁用状态
     * 用于临时关闭某个座位进行维护
     *
     * @param request HTTP请求
     * @param id     座位ID
     * @return 更新后的座位DTO
     */
    @PutMapping("/seats/{id}/toggle")
    public Result<SeatDTO> toggleSeat(HttpServletRequest request, @PathVariable Long id) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        // 查询座位
        Optional<Seat> seatOpt = seatRepository.findById(id);
        if (seatOpt.isEmpty()) {
            return Result.error("座位不存在");
        }

        // 切换启用状态
        Seat seat = seatOpt.get();
        seat.setEnabled(!seat.getEnabled());
        seatRepository.save(seat);

        return Result.success(convertToSeatDTO(seat));
    }

    // ==================== 积分管理模块 ====================

    /**
     * 获取所有积分记录
     * 用于管理员审计所有用户的积分变动
     *
     * @param request HTTP请求
     * @return 所有积分记录的DTO列表
     */
    @GetMapping("/point-records")
    public Result<List<PointRecordDTO>> getAllPointRecords(HttpServletRequest request) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        // 查询所有积分记录
        List<PointRecord> records = pointRecordRepository.findAll();
        List<PointRecordDTO> dtoList = records.stream()
                .map(this::convertToPointRecordDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    /**
     * 删除积分记录（并回滚积分）
     * 用于管理员修正错误的积分记录
     *
     * @param request HTTP请求
     * @param id     要删除的积分记录ID
     * @return 操作结果
     */
    @DeleteMapping("/point-records/{id}")
    public Result<Void> deletePointRecord(HttpServletRequest request, @PathVariable Long id) {
        // 权限校验
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }

        // 查询积分记录
        Optional<PointRecord> recordOpt = pointRecordRepository.findById(id);
        if (recordOpt.isEmpty()) {
            return Result.error("积分记录不存在");
        }

        // 回滚积分（将原积分变动反向处理）
        PointRecord record = recordOpt.get();
        User user = record.getUser();
        int reversePoints = -record.getPoints();  // 取反
        user.setPoints(user.getPoints() + reversePoints);
        userRepository.save(user);

        // 删除记录
        pointRecordRepository.deleteById(id);

        return Result.success();
    }

    // ==================== 实体转换方法 ====================

    /**
     * 用户实体转DTO
     */
    private UserDTO convertToUserDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole());
        dto.setPoints(user.getPoints());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }

    /**
     * 自习室实体转DTO
     */
    private RoomDTO convertToRoomDTO(Room room) {
        RoomDTO dto = new RoomDTO();
        dto.setId(room.getRoomId());
        dto.setName(room.getName());
        dto.setTotalSeats(room.getTotalSeats());
        dto.setDescription(room.getDescription());
        return dto;
    }

    /**
     * 座位实体转DTO
     */
    private SeatDTO convertToSeatDTO(Seat seat) {
        SeatDTO dto = new SeatDTO();
        dto.setId(seat.getId());
        dto.setSeatNumber(seat.getSeatNumber());
        dto.setTableNum(seat.getTableNum());
        dto.setSide(seat.getSide());
        dto.setEnabled(seat.getEnabled());
        if (seat.getRoom() != null) {
            dto.setRoomId(seat.getRoom().getRoomId());
        }
        return dto;
    }

    /**
     * 预约实体转DTO
     */
    private ReservationDTO convertToReservationDTO(Reservation reservation) {
        ReservationDTO dto = new ReservationDTO();
        dto.setId(reservation.getId());
        dto.setRoomName(reservation.getRoom().getName());
        dto.setDate(reservation.getDate());
        dto.setTime(reservation.getTimeRange());
        dto.setSeatNumber(reservation.getSeat().getSeatNumber());
        dto.setStatus(reservation.getStatus());
        dto.setCheckInTime(reservation.getCheckInTime());
        dto.setCheckOutTime(reservation.getCheckOutTime());
        dto.setViolation(reservation.getViolation());
        dto.setUsername(reservation.getUser().getUsername());
        dto.setCreatedAt(reservation.getCreatedAt());
        return dto;
    }

    /**
     * 积分记录实体转DTO
     */
    private PointRecordDTO convertToPointRecordDTO(PointRecord record) {
        PointRecordDTO dto = new PointRecordDTO();
        dto.setId(record.getId());
        dto.setUserId(record.getUser().getId());
        dto.setUsername(record.getUser().getUsername());
        dto.setPoints(record.getPoints());
        dto.setType(record.getType());
        dto.setDescription(record.getDescription());
        dto.setCreatedAt(record.getCreatedAt());
        return dto;
    }
}
