package org.example.springboot.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.springboot.dto.CheckinRequest;
import org.example.springboot.dto.CreateReservationRequest;
import org.example.springboot.dto.ReservationDTO;
import org.example.springboot.dto.Result;
import org.example.springboot.entity.Reservation;
import org.example.springboot.entity.Room;
import org.example.springboot.entity.Seat;
import org.example.springboot.entity.TimeSlot;
import org.example.springboot.entity.User;
import org.example.springboot.repository.AppConfigRepository;
import org.example.springboot.repository.ReservationRepository;
import org.example.springboot.repository.RoomRepository;
import org.example.springboot.repository.SeatRepository;
import org.example.springboot.repository.TimeSlotRepository;
import org.example.springboot.repository.UserRepository;
import org.example.springboot.service.CleanupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 预约模块控制器
 * 核心功能：时段预约（FR-03）、每日限额（FR-10）、时段冲突拦截（FR-15）、
 * 扫码签到（FR-06）、取消预约（FR-04）、清空过期预约（FR-12）
 *
 * 【AI 辅助编程标注】本模块核心方法 create / checkin / resolveSeat 由 AI 辅助生成草稿，
 * 提示词迭代 4 轮（签到 3 轮），人工评审修改 6 处，评审人：章佳琦。
 * 详见《实验12 AI辅助编程实验报告》。
 */
@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    /** 有效预约状态（待签到/已签到） */
    private static final List<String> ACTIVE_STATUSES = Arrays.asList("confirmed", "checked_in");

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private TimeSlotRepository timeSlotRepository;

    @Autowired
    private AppConfigRepository appConfigRepository;

    @Autowired
    private CleanupService cleanupService;

    private Optional<User> currentUser(HttpServletRequest request) {
        return userRepository.findByUsername((String) request.getAttribute("username"));
    }

    private boolean checkAdmin(HttpServletRequest request) {
        Optional<User> userOpt = currentUser(request);
        return userOpt.isPresent() && "ADMIN".equals(userOpt.get().getRole());
    }

    private int configInt(String key, int def) {
        return appConfigRepository.findByConfigKey(key)
                .map(c -> {
                    try {
                        return Integer.parseInt(c.getConfigValue().trim());
                    } catch (NumberFormatException e) {
                        return def;
                    }
                })
                .orElse(def);
    }

    /**
     * 座位解析：座位号优先（前端座位图/二维码均为座位号体系），查不到再按主键 ID 兜底
     * 注意不能主键优先：座位号是纯数字时（如 roomB 的 "1"）会错匹配到其他房间的同号主键
     */
    private Optional<Seat> resolveSeat(Room room, String seatIdOrNumber) {
        if (seatIdOrNumber == null || seatIdOrNumber.isBlank()) {
            return Optional.empty();
        }
        String value = seatIdOrNumber.trim();
        Optional<Seat> byNumber = seatRepository.findByRoomAndSeatNumber(room, value);
        if (byNumber.isPresent()) {
            return byNumber;
        }
        try {
            return seatRepository.findById(Long.parseLong(value));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    /**
     * 查询指定自习室指定日期的活跃预约（座位图占用渲染）
     */
    @GetMapping("/active-by-date")
    public Result<List<ReservationDTO>> getActiveReservationsByDate(
            @RequestParam String roomId,
            @RequestParam String date) {
        Optional<Room> roomOpt = roomRepository.findByRoomId(roomId);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }
        LocalDate localDate;
        try {
            localDate = LocalDate.parse(date);
        } catch (Exception e) {
            return Result.error("日期格式错误");
        }
        List<Reservation> reservations = reservationRepository
                .findActiveReservationsByRoomAndDate(roomOpt.get(), localDate);
        return Result.success(reservations.stream().map(this::convertToDTO).collect(Collectors.toList()));
    }

    /**
     * 创建预约（FR-03）
     * 校验链：违规限制期（FR-11）→ 时段/座位有效性 → 日期合法 → 每日限额（FR-10）
     * → 时段冲突拦截（FR-15：座位维度 + 个人维度）
     */
    @PostMapping("/create")
    public Result<ReservationDTO> create(@RequestBody CreateReservationRequest request, HttpServletRequest httpRequest) {
        Optional<User> userOpt = currentUser(httpRequest);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        User user = userOpt.get();

        // FR-11 违规限制预约期校验
        LocalDate today = LocalDate.now();
        if (user.getRestrictedUntil() != null && !user.getRestrictedUntil().isBefore(today)) {
            return Result.error("您处于违规限制预约期（至 " + user.getRestrictedUntil() + "），暂无法预约");
        }

        Optional<Room> roomOpt = roomRepository.findByRoomId(request.getRoomId());
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }
        Room room = roomOpt.get();

        // FR-09 时段有效性
        if (request.getSlotId() == null) {
            return Result.error("请选择预约时段");
        }
        Optional<TimeSlot> slotOpt = timeSlotRepository.findById(request.getSlotId());
        if (slotOpt.isEmpty() || !Boolean.TRUE.equals(slotOpt.get().getEnabled())) {
            return Result.error("预约时段无效");
        }
        TimeSlot slot = slotOpt.get();

        // 座位解析：seatId 可为主键 ID（数字）或座位号（如 "A01"），也可用独立 seatNumber 字段
        Optional<Seat> seatOpt = resolveSeat(room, request.getSeatId());
        if (seatOpt.isEmpty() && request.getSeatNumber() != null && !request.getSeatNumber().isBlank()) {
            seatOpt = seatRepository.findByRoomAndSeatNumber(room, request.getSeatNumber().trim());
        }
        if (seatOpt.isEmpty()) {
            return Result.error("座位不存在");
        }
        Seat seat = seatOpt.get();
        if (seat.getRoom() == null || !seat.getRoom().getId().equals(room.getId())) {
            return Result.error("座位与房间不匹配");
        }
        if (!Boolean.TRUE.equals(seat.getEnabled())) {
            return Result.error("该座位维护中，暂不可预约");
        }

        // 日期校验：不早于当前日期（DD-13）
        LocalDate date;
        try {
            date = LocalDate.parse(request.getDate());
        } catch (Exception e) {
            return Result.error("日期格式错误");
        }
        if (date.isBefore(today)) {
            return Result.error("预约日期不能早于今天");
        }

        // FR-10 每日限额
        int dailyLimit = configInt("daily_limit", 2);
        long used = reservationRepository.countByUserAndDateAndStatusIn(user, date, ACTIVE_STATUSES);
        if (used >= dailyLimit) {
            return Result.error("已达每日预约上限（" + dailyLimit + " 次）");
        }

        // FR-15 时段冲突拦截
        if (reservationRepository.existsBySeatAndDateAndSlotIdAndStatusIn(seat, date, slot.getId(), ACTIVE_STATUSES)) {
            return Result.error("该座位在所选时段已被预约，请更换座位或时段");
        }
        if (reservationRepository.existsByUserAndDateAndSlotIdAndStatusIn(user, date, slot.getId(), ACTIVE_STATUSES)) {
            return Result.error("您已预约该时段，请勿重复预约");
        }

        // 落库：时段快照 + 签到截止时刻
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setRoom(room);
        reservation.setSeat(seat);
        reservation.setSlot(slot);
        reservation.setDate(date);
        reservation.setTimeRange(slot.getSlotName());
        reservation.setStatus("confirmed");
        // 签到截止 = 时段结束时间 - 10分钟（宽松规则：结束前10分钟仍未签到则违约）
        int cutoffMinutes = configInt("checkin_deadline_minutes", 10);
        reservation.setCheckinDeadline(date.atTime(slot.getEndTime()).minusMinutes(cutoffMinutes));
        reservation.setRemindSent(false);
        reservationRepository.save(reservation);

        // FR-16 预约成功事件通知
        cleanupService.notify(user, "预约成功",
                "您已成功预约 " + room.getName() + " " + seat.getSeatNumber() + " 号座位（"
                        + reservation.getTimeRange() + "），请在时段开始后扫码签到入座。",
                "RESERVE");

        return Result.success(convertToDTO(reservation));
    }

    /**
     * 当前用户预约列表（FR-05）
     */
    @GetMapping("/list")
    public Result<List<ReservationDTO>> list(HttpServletRequest httpRequest) {
        Optional<User> userOpt = currentUser(httpRequest);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        List<Reservation> reservations = reservationRepository.findByUserOrderByCreatedAtDesc(userOpt.get());
        return Result.success(reservations.stream().map(this::convertToDTO).collect(Collectors.toList()));
    }

    /**
     * 所有预约记录（管理员）
     */
    @GetMapping("/all")
    public Result<List<ReservationDTO>> listAll(HttpServletRequest httpRequest) {
        if (!checkAdmin(httpRequest)) {
            return Result.error("无管理员权限");
        }
        return Result.success(reservationRepository.findAll().stream()
                .map(this::convertToDTO).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public Result<ReservationDTO> get(@PathVariable Long id) {
        Optional<Reservation> reservationOpt = reservationRepository.findById(id);
        if (reservationOpt.isEmpty()) {
            return Result.error("预约不存在");
        }
        return Result.success(convertToDTO(reservationOpt.get()));
    }

    /**
     * 取消预约（FR-04）：时段开始前可取消，不记违规
     */
    @PostMapping("/{id}/cancel")
    public Result<ReservationDTO> cancel(@PathVariable Long id, HttpServletRequest httpRequest) {
        Optional<User> userOpt = currentUser(httpRequest);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        Optional<Reservation> reservationOpt = reservationRepository.findById(id);
        if (reservationOpt.isEmpty()) {
            return Result.error("预约不存在");
        }
        Reservation reservation = reservationOpt.get();
        boolean isAdmin = checkAdmin(httpRequest);
        if (!reservation.getUser().getId().equals(userOpt.get().getId()) && !isAdmin) {
            return Result.error("无权操作该预约");
        }
        if (!"confirmed".equals(reservation.getStatus())) {
            return Result.error("仅待签到状态的预约可取消");
        }
        if (reservation.getSlot() != null) {
            LocalDateTime startDateTime = reservation.getDate().atTime(reservation.getSlot().getStartTime());
            if (!LocalDateTime.now().isBefore(startDateTime)) {
                return Result.error("预约时段已开始，无法取消");
            }
        }
        reservation.setStatus("cancelled");
        reservationRepository.save(reservation);
        return Result.success(convertToDTO(reservation));
    }

    /**
     * 扫码签到（FR-06）：二维码内容为房间/座位标识，系统内部核验
     * 核验：学号、房间、座位、时段匹配 + 签到时间窗（时段开始后、截止前）
     */
    @PostMapping("/checkin")
    public Result<ReservationDTO> checkin(@RequestBody CheckinRequest request, HttpServletRequest httpRequest) {
        Optional<User> userOpt = currentUser(httpRequest);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        User user = userOpt.get();
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        // 匹配本人今日待签到预约（房间 + 座位标识）
        Optional<Reservation> matched = reservationRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .filter(r -> today.equals(r.getDate()) && "confirmed".equals(r.getStatus()))
                .filter(r -> r.getRoom() != null && request.getRoomId() != null
                        && request.getRoomId().equals(r.getRoom().getRoomId()))
                .filter(r -> r.getSeat() != null && request.getSeatNumber() != null
                        && request.getSeatNumber().equals(r.getSeat().getSeatNumber()))
                .findFirst();
        if (matched.isEmpty()) {
            return Result.error("未找到匹配的预约，请核对房间与座位");
        }
        Reservation reservation = matched.get();

        // 签到时间窗校验
        if (reservation.getSlot() != null
                && now.isBefore(reservation.getDate().atTime(reservation.getSlot().getStartTime()))) {
            return Result.error("还未到签到时间，请在时段开始后扫码签到");
        }
        if (reservation.getCheckinDeadline() != null && now.isAfter(reservation.getCheckinDeadline())) {
            // 超过签到截止：即时按违规处理（FR-06）
            reservation.setStatus("violated");
            reservationRepository.save(reservation);
            cleanupService.createViolation(user, reservation.getId(), "NO_SHOW",
                    "预约 " + reservation.getDate() + " " + reservation.getTimeRange() + " 超过签到截止时间未签到");
            return Result.error("已超过签到截止时间，该预约已按违规处理");
        }

        reservation.setStatus("checked_in");
        reservation.setCheckInTime(now);
        reservationRepository.save(reservation);
        return Result.success(convertToDTO(reservation));
    }

    /**
     * 学生主动签退：已签到状态的预约可主动签退，记录签退时间并释放座位
     * 状态流转：checked_in → checked_out
     */
    @PostMapping("/{id}/checkout")
    public Result<ReservationDTO> checkout(@PathVariable Long id, HttpServletRequest httpRequest) {
        Optional<User> userOpt = currentUser(httpRequest);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        User user = userOpt.get();

        Optional<Reservation> opt = reservationRepository.findById(id);
        if (opt.isEmpty()) {
            return Result.error("预约不存在");
        }
        Reservation reservation = opt.get();

        // 越权校验：只能签退自己的预约
        if (!reservation.getUser().getId().equals(user.getId())) {
            return Result.error("无权操作他人的预约");
        }
        // 状态校验：仅已签到可签退
        if (!"checked_in".equals(reservation.getStatus())) {
            return Result.error("仅已签到的预约可签退");
        }

        reservation.setStatus("checked_out");
        reservation.setCheckOutTime(LocalDateTime.now());
        reservationRepository.save(reservation);
        return Result.success(convertToDTO(reservation));
    }

    /**
     * 清空过期预约（FR-12，管理员手动触发；定时任务每分钟与每日23:30自动兜底）
     */
    @PostMapping("/cleanup")
    public Result<Integer> cleanup(HttpServletRequest httpRequest) {
        if (!checkAdmin(httpRequest)) {
            return Result.error("无管理员权限");
        }
        return Result.success(cleanupService.markOverdueViolations());
    }

    /**
     * 删除预约记录（管理员）
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest httpRequest) {
        if (!checkAdmin(httpRequest)) {
            return Result.error("无管理员权限");
        }
        if (!reservationRepository.existsById(id)) {
            return Result.error("预约不存在");
        }
        reservationRepository.deleteById(id);
        return Result.success();
    }

    private ReservationDTO convertToDTO(Reservation r) {
        ReservationDTO dto = new ReservationDTO();
        dto.setId(r.getId());
        if (r.getRoom() != null) {
            dto.setRoomId(r.getRoom().getRoomId());
            dto.setRoomName(r.getRoom().getName());
        }
        if (r.getSeat() != null) {
            dto.setSeatNumber(r.getSeat().getSeatNumber());
        }
        dto.setDate(r.getDate());
        dto.setTimeRange(r.getTimeRange());
        dto.setSlotId(r.getSlot() != null ? r.getSlot().getId() : null);
        dto.setStatus(r.getStatus());
        dto.setCheckinDeadline(r.getCheckinDeadline());
        dto.setCheckInTime(r.getCheckInTime());
        dto.setCheckOutTime(r.getCheckOutTime());
        if (r.getUser() != null) {
            dto.setUsername(r.getUser().getUsername());
            dto.setRealName(r.getUser().getRealName());
        }
        dto.setCreatedAt(r.getCreatedAt());
        return dto;
    }
}
