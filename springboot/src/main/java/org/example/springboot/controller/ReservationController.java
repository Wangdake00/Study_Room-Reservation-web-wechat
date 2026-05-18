package org.example.springboot.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.springboot.dto.CreateReservationRequest;
import org.example.springboot.dto.ReservationDTO;
import org.example.springboot.dto.Result;
import org.example.springboot.entity.Reservation;
import org.example.springboot.entity.Room;
import org.example.springboot.entity.Seat;
import org.example.springboot.entity.User;
import org.example.springboot.repository.ReservationRepository;
import org.example.springboot.repository.RoomRepository;
import org.example.springboot.repository.SeatRepository;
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

@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private SeatRepository seatRepository;

    @GetMapping("/active-by-date")
    public Result<List<ReservationDTO>> getActiveReservationsByDate(
            @RequestParam String roomId, 
            @RequestParam String date) {
        Optional<Room> roomOpt = roomRepository.findByRoomId(roomId);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }
        Room room = roomOpt.get();
        LocalDate localDate = LocalDate.parse(date);
        List<Reservation> reservations = reservationRepository.findActiveReservationsByRoomAndDate(room, localDate);
        return Result.success(reservations.stream().map(this::convertToDTO).collect(Collectors.toList()));
    }

    @PostMapping("/create")
    public Result<ReservationDTO> create(@RequestBody CreateReservationRequest request, HttpServletRequest httpRequest) {
        System.out.println("收到预约创建请求: " + request);
        String username = (String) httpRequest.getAttribute("username");
        System.out.println("当前用户username: " + username);
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }

        User user = userOpt.get();
        if (user.getPoints() < 0) {
            return Result.error("积分不足，无法预约");
        }

        Optional<Room> roomOpt = roomRepository.findByRoomId(request.getRoomId());
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }

        Room room = roomOpt.get();
        Optional<Seat> seatOpt = Optional.empty();
        
        if (request.getSeatId() != null) {
            seatOpt = seatRepository.findById(request.getSeatId());
        }
        
        if (seatOpt.isEmpty() && request.getSeatNumber() != null) {
            seatOpt = seatRepository.findByRoomAndSeatNumber(room, request.getSeatNumber());
        }
        
        if (seatOpt.isEmpty()) {
            System.out.println("座位查找失败，roomId=" + request.getRoomId() + ", seatNumber=" + request.getSeatNumber());
            return Result.error("座位不存在");
        }

        Seat seat = seatOpt.get();
        LocalDate date = LocalDate.parse(request.getDate());

        List<String> activeStatuses = Arrays.asList("confirmed", "checkedin");
        boolean exists = reservationRepository.existsBySeatAndDateAndStatusIn(seat, date, activeStatuses);
        if (exists) {
            return Result.error("该座位已被预约");
        }

        String timeRange = String.join(", ", request.getTimes());

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setRoom(room);
        reservation.setSeat(seat);
        reservation.setDate(date);
        reservation.setTimeRange(timeRange);
        reservation.setStatus("confirmed");

        reservationRepository.save(reservation);
        System.out.println("预约创建成功，预约ID=" + reservation.getId());

        return Result.success(convertToDTO(reservation));
    }

    @GetMapping("/list")
    public Result<List<ReservationDTO>> list(HttpServletRequest httpRequest) {
        String username = (String) httpRequest.getAttribute("username");
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }

        List<Reservation> reservations = reservationRepository.findByUserOrderByCreatedAtDesc(userOpt.get());
        List<ReservationDTO> dtoList = reservations.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return Result.success(dtoList);
    }

    @GetMapping("/all")
    public Result<List<ReservationDTO>> listAll() {
        List<Reservation> reservations = reservationRepository.findAll();
        List<ReservationDTO> dtoList = reservations.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    @GetMapping("/{id}")
    public Result<ReservationDTO> get(@PathVariable Long id) {
        Optional<Reservation> reservationOpt = reservationRepository.findById(id);
        if (reservationOpt.isEmpty()) {
            return Result.error("预约不存在");
        }
        return Result.success(convertToDTO(reservationOpt.get()));
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        Optional<Reservation> reservationOpt = reservationRepository.findById(id);
        if (reservationOpt.isEmpty()) {
            return Result.error("预约不存在");
        }

        Reservation reservation = reservationOpt.get();
        if (!"confirmed".equals(reservation.getStatus())) {
            return Result.error("只能取消已确认的预约");
        }

        reservation.setStatus("cancelled");
        reservationRepository.save(reservation);

        return Result.success();
    }

    @PostMapping("/{id}/checkin")
    public Result<ReservationDTO> checkIn(@PathVariable Long id) {
        Optional<Reservation> reservationOpt = reservationRepository.findById(id);
        if (reservationOpt.isEmpty()) {
            return Result.error("预约不存在");
        }

        Reservation reservation = reservationOpt.get();
        if (!"confirmed".equals(reservation.getStatus())) {
            return Result.error("只能签到已确认的预约");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reservationStart = null;

        try {
            String timeRange = reservation.getTimeRange();
            String firstTimeSlot = timeRange.split(",")[0].trim();
            String startTimeStr = firstTimeSlot.split("-")[0].trim();
            int startHour = Integer.parseInt(startTimeStr.split(":")[0]);
            int startMinute = startTimeStr.contains(":") ? Integer.parseInt(startTimeStr.split(":")[1]) : 0;
            
            reservationStart = LocalDateTime.of(
                reservation.getDate().getYear(),
                reservation.getDate().getMonth(),
                reservation.getDate().getDayOfMonth(),
                startHour,
                startMinute
            );
        } catch (Exception e) {
            System.out.println("时间解析异常: " + e.getMessage());
            reservationStart = now;
        }

        System.out.println("签到检查 - 当前时间: " + now + ", 预约开始时间: " + reservationStart);
        if (now.isBefore(reservationStart)) {
            return Result.error("还未到签到时间，请在预约时间段开始后签到");
        }

        reservation.setStatus("checkedin");
        reservation.setCheckInTime(LocalDateTime.now());
        
        User user = reservation.getUser();
        user.setPoints(user.getPoints() + 2);
        userRepository.save(user);
        
        reservationRepository.save(reservation);

        return Result.success(convertToDTO(reservation));
    }

    @PostMapping("/{id}/checkout")
    public Result<ReservationDTO> checkOut(@PathVariable Long id) {
        Optional<Reservation> reservationOpt = reservationRepository.findById(id);
        if (reservationOpt.isEmpty()) {
            return Result.error("预约不存在");
        }

        Reservation reservation = reservationOpt.get();
        if (!"checkedin".equals(reservation.getStatus())) {
            return Result.error("只能签退已签到的预约");
        }

        reservation.setStatus("completed");
        reservation.setCheckOutTime(LocalDateTime.now());
        reservationRepository.save(reservation);

        return Result.success(convertToDTO(reservation));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (!reservationRepository.existsById(id)) {
            return Result.error("预约不存在");
        }
        reservationRepository.deleteById(id);
        return Result.success();
    }

    @PostMapping("/process-expired")
    public Result<Integer> processExpiredReservations() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        int processedCount = 0;
        
        List<Reservation> allReservations = reservationRepository.findAll();
        for (Reservation reservation : allReservations) {
            if (reservation.getViolation() != null && reservation.getViolation()) {
                continue;
            }
            if (!"confirmed".equals(reservation.getStatus()) && !"checkedin".equals(reservation.getStatus())) {
                continue;
            }
            
            String timeRange = reservation.getTimeRange();
            java.time.LocalDateTime reservationEnd = parseReservationEndDateTime(reservation.getDate(), timeRange);
            if (now.isBefore(reservationEnd)) {
                continue;
            }
            
            reservation.setViolation(true);
            User user = reservation.getUser();
            
            if ("confirmed".equals(reservation.getStatus())) {
                user.setPoints(user.getPoints() - 3);
                reservation.setStatus("completed");
            } else if ("checkedin".equals(reservation.getStatus())) {
                if (reservation.getCheckOutTime() == null) {
                    user.setPoints(user.getPoints() - 3);
                    reservation.setStatus("completed");
                }
            }
            
            userRepository.save(user);
            reservationRepository.save(reservation);
            processedCount++;
        }
        
        return Result.success(processedCount);
    }
    
    private java.time.LocalDateTime parseReservationEndDateTime(java.time.LocalDate date, String timeRange) {
        String[] parts = timeRange.split(",");
        String lastSlot = parts[parts.length - 1].trim();
        String[] rangeParts = lastSlot.split("-");
        String endTimeStr = rangeParts[1].trim();
        int endHour = Integer.parseInt(endTimeStr.split(":")[0]);
        return java.time.LocalDateTime.of(date, java.time.LocalTime.of(endHour, 0));
    }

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
