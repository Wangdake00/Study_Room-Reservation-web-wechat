package org.example.springboot.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.springboot.dto.*;
import org.example.springboot.entity.Reservation;
import org.example.springboot.entity.Room;
import org.example.springboot.entity.Seat;
import org.example.springboot.entity.User;
import org.example.springboot.repository.ReservationRepository;
import org.example.springboot.repository.RoomRepository;
import org.example.springboot.repository.SeatRepository;
import org.example.springboot.repository.UserRepository;
import org.example.springboot.repository.ViolationRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 管理员模块控制器
 * 功能：数据看板、用户（学号账号）管理、自习室管理、座位管理（含批量导入 FR-08）、
 * 预约管理（含清空过期预约入口 FR-12）
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private ViolationRecordRepository violationRecordRepository;

    private boolean checkAdmin(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        Optional<User> userOpt = userRepository.findByUsername(username);
        return userOpt.isPresent() && "ADMIN".equals(userOpt.get().getRole());
    }

    /**
     * 数据看板（FR-13 概览）：今日预约/已签到/违规、待处理违规数
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard(HttpServletRequest request) {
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
        data.put("pendingViolations", violationRecordRepository.countByStatus("PENDING"));
        return Result.success(data);
    }

    // ==================== 用户（账号导入）管理 ====================

    @GetMapping("/users")
    public Result<List<UserDTO>> getAllUsers(HttpServletRequest request) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        return Result.success(userRepository.findAll().stream()
                .map(this::convertToUserDTO).collect(Collectors.toList()));
    }

    /** 导入学生账号：username 为学号（FR-01） */
    @PostMapping("/users")
    public Result<UserDTO> createUser(HttpServletRequest request, @RequestBody CreateUserRequest createUserRequest) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        if (userRepository.existsByUsername(createUserRequest.getUsername())) {
            return Result.error("学号已存在");
        }
        User user = new User();
        user.setUsername(createUserRequest.getUsername());
        user.setPassword(createUserRequest.getPassword());
        user.setRealName(createUserRequest.getRealName());
        user.setRole(createUserRequest.getRole() != null ? createUserRequest.getRole() : "USER");
        userRepository.save(user);
        return Result.success(convertToUserDTO(user));
    }

    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(HttpServletRequest request, @PathVariable Long id) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        if (!userRepository.existsById(id)) {
            return Result.error("用户不存在");
        }
        userRepository.deleteById(id);
        return Result.success();
    }

    // ==================== 预约管理 ====================

    @GetMapping("/reservations")
    public Result<List<ReservationDTO>> getAllReservations(HttpServletRequest request) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        return Result.success(reservationRepository.findAll().stream()
                .map(this::convertToReservationDTO).collect(Collectors.toList()));
    }

    @DeleteMapping("/reservations/{id}")
    public Result<Void> deleteReservation(HttpServletRequest request, @PathVariable Long id) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        if (!reservationRepository.existsById(id)) {
            return Result.error("预约不存在");
        }
        reservationRepository.deleteById(id);
        return Result.success();
    }

    // ==================== 自习室管理 ====================

    @GetMapping("/rooms")
    public Result<List<RoomDTO>> getAllRooms(HttpServletRequest request) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        return Result.success(roomRepository.findAll().stream()
                .map(this::convertToRoomDTO).collect(Collectors.toList()));
    }

    @PostMapping("/rooms")
    public Result<RoomDTO> createRoom(HttpServletRequest request, @RequestBody RoomDTO dto) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        Room room = new Room();
        room.setRoomId(dto.getId());
        room.setName(dto.getName());
        room.setTotalSeats(dto.getTotalSeats());
        room.setDescription(dto.getDescription());
        roomRepository.save(room);
        return Result.success(convertToRoomDTO(room));
    }

    @PutMapping("/rooms/{id}")
    public Result<RoomDTO> updateRoom(HttpServletRequest request, @PathVariable Long id, @RequestBody RoomDTO dto) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        Optional<Room> roomOpt = roomRepository.findById(id);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }
        Room room = roomOpt.get();
        room.setName(dto.getName());
        room.setTotalSeats(dto.getTotalSeats());
        room.setDescription(dto.getDescription());
        roomRepository.save(room);
        return Result.success(convertToRoomDTO(room));
    }

    @DeleteMapping("/rooms/{id}")
    public Result<Void> deleteRoom(HttpServletRequest request, @PathVariable Long id) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        if (!roomRepository.existsById(id)) {
            return Result.error("自习室不存在");
        }
        roomRepository.deleteById(id);
        return Result.success();
    }

    // ==================== 座位管理（含批量导入 FR-08） ====================

    @GetMapping("/seats")
    public Result<List<SeatDTO>> getAllSeats(HttpServletRequest request, @RequestParam(required = false) String roomId) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        List<Seat> seats;
        if (roomId != null) {
            Optional<Room> roomOpt = roomRepository.findByRoomId(roomId);
            if (roomOpt.isEmpty()) {
                return Result.error("自习室不存在");
            }
            seats = seatRepository.findByRoomWithRoom(roomOpt.get());
        } else {
            seats = seatRepository.findAllWithRoom();
        }
        return Result.success(seats.stream().map(this::convertToSeatDTO).collect(Collectors.toList()));
    }

    @PostMapping("/seats")
    public Result<SeatDTO> createSeat(HttpServletRequest request, @RequestBody CreateSeatRequest requestBody) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        Optional<Room> roomOpt = roomRepository.findByRoomId(requestBody.getRoomId());
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }
        Seat seat = new Seat();
        seat.setSeatNumber(requestBody.getSeatNumber());
        seat.setRoom(roomOpt.get());
        seat.setTableNum(requestBody.getTableNum());
        seat.setSide(requestBody.getSide());
        seat.setEnabled(true);
        seatRepository.save(seat);
        return Result.success(convertToSeatDTO(seat));
    }

    /** FR-08 批量导入座位：同号座位自动跳过 */
    @PostMapping("/seats/batch-import")
    public Result<Map<String, Object>> batchImportSeats(HttpServletRequest request, @RequestBody BatchSeatRequest body) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        Optional<Room> roomOpt = roomRepository.findByRoomId(body.getRoomId());
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }
        Room room = roomOpt.get();
        int imported = 0;
        int skipped = 0;
        if (body.getSeats() != null) {
            for (BatchSeatRequest.SeatItem item : body.getSeats()) {
                if (item.getSeatNumber() == null || item.getSeatNumber().trim().isEmpty()) {
                    skipped++;
                    continue;
                }
                String seatNumber = item.getSeatNumber().trim();
                if (seatRepository.existsByRoomAndSeatNumber(room, seatNumber)) {
                    skipped++;
                    continue;
                }
                Seat seat = new Seat();
                seat.setSeatNumber(seatNumber);
                seat.setRoom(room);
                seat.setTableNum(item.getTableNum());
                seat.setSide(item.getSide());
                seat.setEnabled(true);
                seatRepository.save(seat);
                imported++;
            }
        }
        Map<String, Object> data = new HashMap<>();
        data.put("imported", imported);
        data.put("skipped", skipped);
        return Result.success(data);
    }

    @DeleteMapping("/seats/{id}")
    public Result<Void> deleteSeat(HttpServletRequest request, @PathVariable Long id) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        if (!seatRepository.existsById(id)) {
            return Result.error("座位不存在");
        }
        seatRepository.deleteById(id);
        return Result.success();
    }

    @PutMapping("/seats/{id}/toggle")
    public Result<SeatDTO> toggleSeat(HttpServletRequest request, @PathVariable Long id) {
        if (!checkAdmin(request)) {
            return Result.error("无管理员权限");
        }
        Optional<Seat> seatOpt = seatRepository.findById(id);
        if (seatOpt.isEmpty()) {
            return Result.error("座位不存在");
        }
        Seat seat = seatOpt.get();
        seat.setEnabled(!seat.getEnabled());
        seatRepository.save(seat);
        return Result.success(convertToSeatDTO(seat));
    }

    // ==================== 实体转换 ====================

    private UserDTO convertToUserDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRealName(user.getRealName());
        dto.setRole(user.getRole());
        dto.setRestrictedUntil(user.getRestrictedUntil());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }

    private RoomDTO convertToRoomDTO(Room room) {
        RoomDTO dto = new RoomDTO();
        dto.setId(room.getRoomId());
        dto.setName(room.getName());
        dto.setTotalSeats(room.getTotalSeats());
        dto.setDescription(room.getDescription());
        return dto;
    }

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

    private ReservationDTO convertToReservationDTO(Reservation reservation) {
        ReservationDTO dto = new ReservationDTO();
        dto.setId(reservation.getId());
        if (reservation.getRoom() != null) {
            dto.setRoomId(reservation.getRoom().getRoomId());
            dto.setRoomName(reservation.getRoom().getName());
        }
        if (reservation.getSeat() != null) {
            dto.setSeatNumber(reservation.getSeat().getSeatNumber());
        }
        dto.setDate(reservation.getDate());
        dto.setTimeRange(reservation.getTimeRange());
        dto.setSlotId(reservation.getSlot() != null ? reservation.getSlot().getId() : null);
        dto.setStatus(reservation.getStatus());
        dto.setCheckinDeadline(reservation.getCheckinDeadline());
        dto.setCheckInTime(reservation.getCheckInTime());
        dto.setCheckOutTime(reservation.getCheckOutTime());
        if (reservation.getUser() != null) {
            dto.setUsername(reservation.getUser().getUsername());
            dto.setRealName(reservation.getUser().getRealName());
        }
        dto.setCreatedAt(reservation.getCreatedAt());
        return dto;
    }
}
