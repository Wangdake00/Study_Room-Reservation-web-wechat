package org.example.springboot.controller;

import org.example.springboot.dto.*;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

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

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard() {
        Map<String, Object> data = new HashMap<>();

        long userCount = userRepository.count();
        long roomCount = roomRepository.count();
        long seatCount = seatRepository.count();
        long reservationCount = reservationRepository.count();

        data.put("userCount", userCount);
        data.put("roomCount", roomCount);
        data.put("seatCount", seatCount);
        data.put("reservationCount", reservationCount);

        return Result.success(data);
    }

    @GetMapping("/users")
    public Result<List<UserDTO>> getAllUsers() {
        List<User> users = userRepository.findAll();
        List<UserDTO> dtoList = users.stream()
                .map(this::convertToUserDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    @PostMapping("/users")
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
        return Result.success(convertToUserDTO(user));
    }

    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return Result.error("用户不存在");
        }
        userRepository.deleteById(id);
        return Result.success();
    }
    
    @PostMapping("/users/{id}/adjust-points")
    public Result<Integer> adjustPoints(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        
        User targetUser = userOpt.get();
        Integer pointsChange = (Integer) params.get("points");
        targetUser.setPoints(targetUser.getPoints() + pointsChange);
        userRepository.save(targetUser);
        
        return Result.success(targetUser.getPoints());
    }

    @GetMapping("/reservations")
    public Result<List<ReservationDTO>> getAllReservations() {
        List<Reservation> reservations = reservationRepository.findAll();
        List<ReservationDTO> dtoList = reservations.stream()
                .map(this::convertToReservationDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    @DeleteMapping("/reservations/{id}")
    public Result<Void> deleteReservation(@PathVariable Long id) {
        if (!reservationRepository.existsById(id)) {
            return Result.error("预约不存在");
        }
        reservationRepository.deleteById(id);
        return Result.success();
    }

    @GetMapping("/rooms")
    public Result<List<RoomDTO>> getAllRooms() {
        List<Room> rooms = roomRepository.findAll();
        List<RoomDTO> dtoList = rooms.stream()
                .map(this::convertToRoomDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    @PostMapping("/rooms")
    public Result<RoomDTO> createRoom(@RequestBody RoomDTO dto) {
        Room room = new Room();
        room.setRoomId(dto.getId());
        room.setName(dto.getName());
        room.setTotalSeats(dto.getTotalSeats());
        room.setDescription(dto.getDescription());

        roomRepository.save(room);
        return Result.success(convertToRoomDTO(room));
    }

    @PutMapping("/rooms/{id}")
    public Result<RoomDTO> updateRoom(@PathVariable Long id, @RequestBody RoomDTO dto) {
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
    public Result<Void> deleteRoom(@PathVariable Long id) {
        if (!roomRepository.existsById(id)) {
            return Result.error("自习室不存在");
        }
        roomRepository.deleteById(id);
        return Result.success();
    }

    @GetMapping("/seats")
    public Result<List<SeatDTO>> getAllSeats(@RequestParam(required = false) String roomId) {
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

        List<SeatDTO> dtoList = seats.stream()
                .map(this::convertToSeatDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    @PostMapping("/seats")
    public Result<SeatDTO> createSeat(@RequestBody CreateSeatRequest request) {
        Optional<Room> roomOpt = roomRepository.findByRoomId(request.getRoomId());
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }

        Seat seat = new Seat();
        seat.setSeatNumber(request.getSeatNumber());
        seat.setRoom(roomOpt.get());
        seat.setTableNum(request.getTableNum());
        seat.setSide(request.getSide());
        seat.setEnabled(true);

        seatRepository.save(seat);
        return Result.success(convertToSeatDTO(seat));
    }

    @DeleteMapping("/seats/{id}")
    public Result<Void> deleteSeat(@PathVariable Long id) {
        if (!seatRepository.existsById(id)) {
            return Result.error("座位不存在");
        }
        seatRepository.deleteById(id);
        return Result.success();
    }

    @PutMapping("/seats/{id}/toggle")
    public Result<SeatDTO> toggleSeat(@PathVariable Long id) {
        Optional<Seat> seatOpt = seatRepository.findById(id);
        if (seatOpt.isEmpty()) {
            return Result.error("座位不存在");
        }

        Seat seat = seatOpt.get();
        seat.setEnabled(!seat.getEnabled());
        seatRepository.save(seat);

        return Result.success(convertToSeatDTO(seat));
    }

    private UserDTO convertToUserDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole());
        dto.setPoints(user.getPoints());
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
