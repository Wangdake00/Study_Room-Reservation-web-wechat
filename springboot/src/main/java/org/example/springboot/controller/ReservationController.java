package org.example.springboot.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.springboot.dto.CreateReservationRequest;
import org.example.springboot.dto.ReservationDTO;
import org.example.springboot.dto.Result;
import org.example.springboot.entity.Reservation;
import org.example.springboot.entity.Room;
import org.example.springboot.entity.Seat;
import org.example.springboot.entity.PointRecord;
import org.example.springboot.entity.User;
import org.example.springboot.repository.ReservationRepository;
import org.example.springboot.repository.RoomRepository;
import org.example.springboot.repository.SeatRepository;
import org.example.springboot.repository.PointRecordRepository;
import org.example.springboot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 预约模块控制器 - 处理座位预约相关的REST API请求
 * 核心功能：座位预约、签到签退、违约处理、积分扣减
 */
@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    /**
     * 预约数据访问层 - Spring Data JPA自动实现CRUD操作
     */
    @Autowired
    private ReservationRepository reservationRepository;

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
     * 积分记录数据访问层
     */
    @Autowired
    private PointRecordRepository pointRecordRepository;

    /**
     * 查询指定自习室指定日期的活跃预约
     * 用于展示座位占用情况
     *
     * @param roomId 自习室ID
     * @param date   查询日期（格式：YYYY-MM-DD）
     * @return 该日期该自习室的所有活跃预约列表
     */
    @GetMapping("/active-by-date")
    public Result<List<ReservationDTO>> getActiveReservationsByDate(
            @RequestParam String roomId,
            @RequestParam String date) {
        // 1. 根据roomId查询自习室是否存在
        Optional<Room> roomOpt = roomRepository.findByRoomId(roomId);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }
        Room room = roomOpt.get();
        // 2. 解析日期字符串为LocalDate对象
        LocalDate localDate = LocalDate.parse(date);
        // 3. 查询该自习室该日期的所有活跃预约（状态为confirmed或checkedin）
        List<Reservation> reservations = reservationRepository.findActiveReservationsByRoomAndDate(room, localDate);
        // 4. 转换为DTO列表并返回
        return Result.success(reservations.stream().map(this::convertToDTO).collect(Collectors.toList()));
    }

    /**
     * 创建预约接口 - 核心预约功能
     * 预约流程：检查积分 → 验证时间 → 检查座位可用性 → 扣除积分 → 创建预约
     *
     * @param request     预约请求（包含roomId、seatId、date、times等）
     * @param httpRequest HTTP请求（包含JWT拦截器注入的username）
     * @return 创建的预约DTO
     */
    @PostMapping("/create")
    public Result<ReservationDTO> create(@RequestBody CreateReservationRequest request, HttpServletRequest httpRequest) {
        // ========== Step 1: 获取当前登录用户 ==========
        String username = (String) httpRequest.getAttribute("username");
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        User user = userOpt.get();

        // ========== Step 2: 积分门槛检查 - 积分小于0时禁止预约 ==========
        if (user.getPoints() < 0) {
            return Result.error("积分不足，无法预约");
        }

        // ========== Step 3: 预约时间合法性验证 ==========
        LocalDateTime now = LocalDateTime.now();
        // 获取预约的最后一个时间段，计算结束时间
        String lastTime = request.getTimes().get(request.getTimes().size() - 1);
        String endTimeStr = lastTime.split("-")[1].trim();
        LocalDateTime endDateTime = LocalDate.parse(request.getDate()).atTime(
            Integer.parseInt(endTimeStr.split(":")[0]),
            Integer.parseInt(endTimeStr.split(":")[1])
        );
        // 计算当前时间与预约结束时间的差值（分钟）
        long minutesDiff = java.time.Duration.between(now, endDateTime).toMinutes();
        // 预约结束时间必须距离当前时间超过30分钟，防止短时预约
        if (minutesDiff <= 30) {
            return Result.error("预约结束时间必须距离当前时间超过30分钟");
        }

        // ========== Step 4: 查询自习室 ==========
        Optional<Room> roomOpt = roomRepository.findByRoomId(request.getRoomId());
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }
        Room room = roomOpt.get();

        // ========== Step 5: 查询座位 ==========
        Optional<Seat> seatOpt = Optional.empty();
        // 优先通过seatId查询
        if (request.getSeatId() != null) {
            seatOpt = seatRepository.findById(request.getSeatId());
        }
        // 若seatId为空，则通过座位号查询
        if (seatOpt.isEmpty() && request.getSeatNumber() != null) {
            seatOpt = seatRepository.findByRoomAndSeatNumber(room, request.getSeatNumber());
        }
        if (seatOpt.isEmpty()) {
            return Result.error("座位不存在");
        }
        Seat seat = seatOpt.get();

        // ========== Step 6: 检查座位是否已被预约 ==========
        LocalDate date = LocalDate.parse(request.getDate());
        // 查询该座位该日期是否有活跃预约（confirmed或checkedin状态）
        List<String> activeStatuses = Arrays.asList("confirmed", "checkedin");
        boolean exists = reservationRepository.existsBySeatAndDateAndStatusIn(seat, date, activeStatuses);
        if (exists) {
            return Result.error("该座位已被预约");
        }

        // ========== Step 7: 拼接时间段字符串 ==========
        String timeRange = String.join(", ", request.getTimes());

        // ========== Step 8: 创建预约实体 ==========
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setRoom(room);
        reservation.setSeat(seat);
        reservation.setDate(date);
        reservation.setTimeRange(timeRange);
        reservation.setStatus("confirmed");  // 初始状态为已确认

        // ========== Step 9: 扣除预约积分（-1积分）==========
        int pointsDeducted = 1;
        user.setPoints(user.getPoints() - pointsDeducted);
        userRepository.save(user);

        // ========== Step 10: 记录积分变动明细 ==========
        PointRecord record = new PointRecord();
        record.setUser(user);
        record.setPoints(-pointsDeducted);  // 负数表示支出
        record.setType("SPEND");            // 类型：支出
        record.setDescription("预约座位扣除");
        pointRecordRepository.save(record);

        // ========== Step 11: 保存预约并返回 ==========
        reservationRepository.save(reservation);
        return Result.success(convertToDTO(reservation));
    }

    /**
     * 获取当前用户的预约列表
     * 按创建时间降序排列，展示用户的所有预约记录
     *
     * @param httpRequest HTTP请求
     * @return 当前用户的预约列表
     */
    @GetMapping("/list")
    public Result<List<ReservationDTO>> list(HttpServletRequest httpRequest) {
        String username = (String) httpRequest.getAttribute("username");
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }

        // 查询该用户的所有预约，按创建时间降序
        List<Reservation> reservations = reservationRepository.findByUserOrderByCreatedAtDesc(userOpt.get());
        List<ReservationDTO> dtoList = reservations.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return Result.success(dtoList);
    }

    /**
     * 获取所有预约记录（管理员功能）
     *
     * @return 所有用户的预约列表
     */
    @GetMapping("/all")
    public Result<List<ReservationDTO>> listAll() {
        List<Reservation> reservations = reservationRepository.findAll();
        List<ReservationDTO> dtoList = reservations.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    /**
     * 根据ID获取单个预约详情
     *
     * @param id 预约ID
     * @return 预约详细信息
     */
    @GetMapping("/{id}")
    public Result<ReservationDTO> get(@PathVariable Long id) {
        Optional<Reservation> reservationOpt = reservationRepository.findById(id);
        if (reservationOpt.isEmpty()) {
            return Result.error("预约不存在");
        }
        return Result.success(convertToDTO(reservationOpt.get()));
    }

    /**
     * 取消预约接口
     * 只能取消状态为"confirmed"的预约
     *
     * @param id 预约ID
     * @return 操作结果
     */
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        Optional<Reservation> reservationOpt = reservationRepository.findById(id);
        if (reservationOpt.isEmpty()) {
            return Result.error("预约不存在");
        }

        Reservation reservation = reservationOpt.get();
        // 只能取消已确认状态的预约
        if (!"confirmed".equals(reservation.getStatus())) {
            return Result.error("只能取消已确认的预约");
        }

        // 将状态改为已取消
        reservation.setStatus("cancelled");
        reservationRepository.save(reservation);

        return Result.success();
    }

    /**
     * 预约签到接口 - 核心签到功能
     * 用户到达自习室后，在预约时间段开始后进行签到
     * 按时签到可获得2积分奖励（净收益：2-1=1）
     *
     * @param id 预约ID
     * @return 签到后的预约DTO
     */
    @PostMapping("/{id}/checkin")
    public Result<ReservationDTO> checkIn(@PathVariable Long id) {
        // ========== Step 1: 查询预约 ==========
        Optional<Reservation> reservationOpt = reservationRepository.findById(id);
        if (reservationOpt.isEmpty()) {
            return Result.error("预约不存在");
        }

        Reservation reservation = reservationOpt.get();
        // ========== Step 2: 检查预约状态是否为已确认 ==========
        if (!"confirmed".equals(reservation.getStatus())) {
            return Result.error("只能签到已确认的预约");
        }

        // ========== Step 3: 检查是否到了预约开始时间 ==========
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reservationStart = null;

        try {
            // 解析预约时间段，获取第一个时间段的开始时间
            String timeRange = reservation.getTimeRange();
            String firstTimeSlot = timeRange.split(",")[0].trim();
            String startTimeStr = firstTimeSlot.split("-")[0].trim();
            int startHour = Integer.parseInt(startTimeStr.split(":")[0]);
            int startMinute = startTimeStr.contains(":") ? Integer.parseInt(startTimeStr.split(":")[1]) : 0;

            // 构建预约开始时间的LocalDateTime对象
            reservationStart = LocalDateTime.of(
                reservation.getDate().getYear(),
                reservation.getDate().getMonth(),
                reservation.getDate().getDayOfMonth(),
                startHour,
                startMinute
            );
        } catch (Exception e) {
            // 解析失败时，使用当前时间
            reservationStart = now;
        }

        // ========== Step 4: 签到时间校验 ==========
        // 只有在预约时间段开始后才能签到
        if (now.isBefore(reservationStart)) {
            return Result.error("还未到签到时间，请在预约时间段开始后签到");
        }

        // ========== Step 5: 更新预约状态为已签到 ==========
        reservation.setStatus("checkedin");
        reservation.setCheckInTime(LocalDateTime.now());

        // ========== Step 6: 签到奖励积分（+2）==========
        User user = reservation.getUser();
        user.setPoints(user.getPoints() + 2);  // 签到奖励2积分
        userRepository.save(user);

        // ========== Step 7: 记录积分变动明细 ==========
        PointRecord record = new PointRecord();
        record.setUser(user);
        record.setPoints(2);               // 正数表示获得
        record.setType("EARN");            // 类型：获得
        record.setDescription("预约签到奖励");
        pointRecordRepository.save(record);

        // ========== Step 8: 保存预约并返回 ==========
        reservationRepository.save(reservation);
        return Result.success(convertToDTO(reservation));
    }

    /**
     * 预约签退接口
     * 用户学习完毕后进行签退，记录实际学习时长
     *
     * @param id 预约ID
     * @return 签退后的预约DTO
     */
    @PostMapping("/{id}/checkout")
    public Result<ReservationDTO> checkOut(@PathVariable Long id) {
        Optional<Reservation> reservationOpt = reservationRepository.findById(id);
        if (reservationOpt.isEmpty()) {
            return Result.error("预约不存在");
        }

        Reservation reservation = reservationOpt.get();
        // 只能签退已签到的预约
        if (!"checkedin".equals(reservation.getStatus())) {
            return Result.error("只能签退已签到的预约");
        }

        // 更新状态为已完成，记录签退时间
        reservation.setStatus("completed");
        reservation.setCheckOutTime(LocalDateTime.now());
        reservationRepository.save(reservation);

        return Result.success(convertToDTO(reservation));
    }

    /**
     * 删除预约接口（管理员功能）
     *
     * @param id 预约ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (!reservationRepository.existsById(id)) {
            return Result.error("预约不存在");
        }
        reservationRepository.deleteById(id);
        return Result.success();
    }

    /**
     * 处理过期预约接口 - 核心违约惩罚功能
     * 系统定期调用此接口，检查所有预约是否过期
     * 对未签到和未签退的用户扣除3积分作为惩罚
     *
     * @return 被处理的过期预约数量
     */
    @PostMapping("/process-expired")
    public Result<Integer> processExpiredReservations() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        int processedCount = 0;

        // ========== Step 1: 遍历所有预约 ==========
        List<Reservation> allReservations = reservationRepository.findAll();
        for (Reservation reservation : allReservations) {
            // 跳过已处理过的违规预约
            if (reservation.getViolation() != null && reservation.getViolation()) {
                continue;
            }
            // 只处理活跃状态的预约（confirmed或checkedin）
            if (!"confirmed".equals(reservation.getStatus()) && !"checkedin".equals(reservation.getStatus())) {
                continue;
            }

            // ========== Step 2: 计算预约结束时间 ==========
            String timeRange = reservation.getTimeRange();
            java.time.LocalDateTime reservationEnd = parseReservationEndDateTime(reservation.getDate(), timeRange);

            // 如果当前时间未超过预约结束时间，跳过
            if (now.isBefore(reservationEnd)) {
                continue;
            }

            // ========== Step 3: 标记为违规 ==========
            reservation.setViolation(true);
            User user = reservation.getUser();

            // ========== Step 4: 未签到违规处理 ==========
            // 预约已过期但状态仍为confirmed，说明用户未按时签到
            if ("confirmed".equals(reservation.getStatus())) {
                user.setPoints(user.getPoints() - 3);  // 扣除3积分作为惩罚

                // 记录积分变动
                PointRecord record = new PointRecord();
                record.setUser(user);
                record.setPoints(-3);               // 负数表示扣除
                record.setType("SPEND");
                record.setDescription("未签到违规扣除");
                pointRecordRepository.save(record);

                // 更新预约状态为已完成
                reservation.setStatus("completed");
            }

            // ========== Step 5: 未签退违规处理 ==========
            // 用户已签到但未在预约结束前签退
            else if ("checkedin".equals(reservation.getStatus())) {
                if (reservation.getCheckOutTime() == null) {
                    user.setPoints(user.getPoints() - 3);  // 扣除3积分作为惩罚

                    // 记录积分变动
                    PointRecord record = new PointRecord();
                    record.setUser(user);
                    record.setPoints(-3);
                    record.setType("SPEND");
                    record.setDescription("未签退违规扣除");
                    pointRecordRepository.save(record);

                    // 更新预约状态为已完成
                    reservation.setStatus("completed");
                }
            }

            // ========== Step 6: 保存用户和预约的更改 ==========
            userRepository.save(user);
            reservationRepository.save(reservation);
            processedCount++;
        }

        return Result.success(processedCount);
    }

    /**
     * 解析预约结束时间
     * 从时间段字符串中提取最后一个时间段的结束时间
     * 例如："09:00-11:00, 13:00-15:00" 返回15:00对应的LocalDateTime
     *
     * @param date      预约日期
     * @param timeRange 时间段字符串
     * @return 预约结束时间的LocalDateTime对象
     */
    private java.time.LocalDateTime parseReservationEndDateTime(java.time.LocalDate date, String timeRange) {
        // 按逗号分隔多个时间段，取最后一个
        String[] parts = timeRange.split(",");
        String lastSlot = parts[parts.length - 1].trim();
        // 分离开始和结束时间，取结束时间
        String[] rangeParts = lastSlot.split("-");
        String endTimeStr = rangeParts[1].trim();
        int endHour = Integer.parseInt(endTimeStr.split(":")[0]);
        // 构建并返回结束时间的LocalDateTime
        return java.time.LocalDateTime.of(date, java.time.LocalTime.of(endHour, 0));
    }

    /**
     * 预约实体转DTO工具方法
     * 将数据库实体转换为前端需要的DTO对象
     */
    private ReservationDTO convertToDTO(Reservation reservation) {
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
}
