package org.example.springboot.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.springboot.dto.Result;
import org.example.springboot.entity.Reservation;
import org.example.springboot.entity.Room;
import org.example.springboot.entity.Seat;
import org.example.springboot.entity.User;
import org.example.springboot.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 座位使用率统计（FR-13）
 * 使用率 = 已签到人次 /（启用座位数 × 启用时段数 × 天数）
 */
@RestController
@RequestMapping("/api/stats")
public class StatisticsController {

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
    private ViolationRecordRepository violationRecordRepository;

    private boolean checkAdmin(HttpServletRequest request) {
        Optional<User> userOpt = userRepository.findByUsername((String) request.getAttribute("username"));
        return userOpt.isPresent() && "ADMIN".equals(userOpt.get().getRole());
    }

    /** 概览统计（看板卡片） */
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview(HttpServletRequest request) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        LocalDate today = LocalDate.now();
        List<String> allStatuses = Arrays.asList("confirmed", "checked_in", "cancelled", "violated");

        Map<String, Object> data = new HashMap<>();
        data.put("userCount", userRepository.count());
        data.put("roomCount", roomRepository.count());
        data.put("seatCount", seatRepository.count());
        data.put("reservationCount", reservationRepository.count());
        data.put("todayReservations", reservationRepository.countByDateAndStatusIn(today, allStatuses));
        data.put("todayCheckins", reservationRepository.countByDateAndStatus(today, "checked_in"));
        data.put("todayViolations", reservationRepository.countByDateAndStatus(today, "violated"));
        data.put("violationTotal", violationRecordRepository.count());
        return Result.success(data);
    }

    /**
     * 使用率统计：按房间汇总 + 按日期趋势
     * @param start 起始日期 YYYY-MM-DD
     * @param end   结束日期 YYYY-MM-DD
     */
    @GetMapping("/usage")
    public Result<Map<String, Object>> usage(HttpServletRequest request,
                                             @RequestParam String start,
                                             @RequestParam String end) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        LocalDate startDate;
        LocalDate endDate;
        try {
            startDate = LocalDate.parse(start);
            endDate = LocalDate.parse(end);
        } catch (Exception e) {
            return Result.error("日期格式错误");
        }
        if (endDate.isBefore(startDate)) {
            return Result.error("结束日期不能早于起始日期");
        }
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;

        List<Room> rooms = roomRepository.findAll();
        int slotCount = timeSlotRepository.findByEnabledTrueOrderByStartTimeAsc().size();

        // 已签到预约：roomId -> date -> 次数
        List<Reservation> reservations = reservationRepository.findByDateBetween(startDate, endDate);
        Map<Long, Map<LocalDate, Long>> checkinMap = new HashMap<>();
        for (Reservation r : reservations) {
            if (!"checked_in".equals(r.getStatus()) || r.getRoom() == null) {
                continue;
            }
            checkinMap.computeIfAbsent(r.getRoom().getId(), k -> new HashMap<>())
                    .merge(r.getDate(), 1L, Long::sum);
        }

        // 按房间汇总
        List<Map<String, Object>> summary = new ArrayList<>();
        int totalEnabledSeats = 0;
        for (Room room : rooms) {
            int enabledSeats = seatRepository.findByRoomAndEnabledTrue(room).size();
            totalEnabledSeats += enabledSeats;
            long checkins = checkinMap.getOrDefault(room.getId(), Collections.emptyMap())
                    .values().stream().mapToLong(Long::longValue).sum();
            long capacity = (long) enabledSeats * slotCount * days;
            Map<String, Object> row = new HashMap<>();
            row.put("roomId", room.getRoomId());
            row.put("roomName", room.getName());
            row.put("checkins", checkins);
            row.put("capacity", capacity);
            row.put("rate", capacity > 0 ? Math.round(checkins * 1000.0 / capacity) / 10.0 : 0.0);
            summary.add(row);
        }

        // 按日期趋势
        List<Map<String, Object>> daily = new ArrayList<>();
        for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            final LocalDate day = d;
            long dayCheckins = checkinMap.values().stream()
                    .mapToLong(m -> m.getOrDefault(day, 0L)).sum();
            long capacity = (long) totalEnabledSeats * slotCount;
            Map<String, Object> row = new HashMap<>();
            row.put("date", d.toString());
            row.put("checkins", dayCheckins);
            row.put("rate", capacity > 0 ? Math.round(dayCheckins * 1000.0 / capacity) / 10.0 : 0.0);
            daily.add(row);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("summary", summary);
        data.put("daily", daily);
        return Result.success(data);
    }
}
