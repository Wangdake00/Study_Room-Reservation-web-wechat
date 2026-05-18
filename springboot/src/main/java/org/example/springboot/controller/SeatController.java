package org.example.springboot.controller;

import org.example.springboot.dto.CreateSeatRequest;
import org.example.springboot.dto.Result;
import org.example.springboot.dto.SeatDTO;
import org.example.springboot.entity.Room;
import org.example.springboot.entity.Seat;
import org.example.springboot.repository.RoomRepository;
import org.example.springboot.repository.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/seat")
public class SeatController {

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private RoomRepository roomRepository;

    @GetMapping("/list")
    public Result<List<SeatDTO>> list(@RequestParam String roomId, @RequestParam String date) {
        Optional<Room> roomOpt = roomRepository.findByRoomId(roomId);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }

        Room room = roomOpt.get();
        List<Seat> seats = seatRepository.findByRoom(room);
        List<SeatDTO> dtoList = seats.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return Result.success(dtoList);
    }

    @GetMapping("/status")
    public Result<Map<String, Object>> getStatus(@RequestParam String roomId, @RequestParam String date) {
        Optional<Room> roomOpt = roomRepository.findByRoomId(roomId);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }

        Room room = roomOpt.get();
        LocalDate localDate = LocalDate.parse(date);

        List<Seat> allSeats = seatRepository.findByRoom(room);
        List<Seat> availableSeats = seatRepository.findAvailableSeatsByRoomAndDate(room, localDate);

        Map<String, Object> result = new HashMap<>();
        result.put("total", allSeats.size());
        result.put("available", availableSeats.size());
        result.put("booked", allSeats.size() - availableSeats.size());

        return Result.success(result);
    }

    @GetMapping("/detailed-status")
    public Result<List<Map<String, Object>>> getDetailedStatus(@RequestParam String roomId, @RequestParam String date) {
        Optional<Room> roomOpt = roomRepository.findByRoomId(roomId);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }

        Room room = roomOpt.get();
        LocalDate localDate = LocalDate.parse(date);

        List<Seat> allSeats = seatRepository.findByRoom(room);
        List<Seat> availableSeats = seatRepository.findAvailableSeatsByRoomAndDate(room, localDate);

        List<Map<String, Object>> statusList = allSeats.stream()
                .map(seat -> {
                    Map<String, Object> status = new HashMap<>();
                    status.put("seatNumber", Integer.parseInt(seat.getSeatNumber()));
                    boolean isAvailable = availableSeats.contains(seat);
                    status.put("status", isAvailable ? "available" : "booked");
                    return status;
                })
                .collect(Collectors.toList());

        return Result.success(statusList);
    }

    @PostMapping("/create")
    public Result<SeatDTO> create(@RequestBody CreateSeatRequest request) {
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
        return Result.success(convertToDTO(seat));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (!seatRepository.existsById(id)) {
            return Result.error("座位不存在");
        }
        seatRepository.deleteById(id);
        return Result.success();
    }

    @PutMapping("/{id}/disable")
    public Result<SeatDTO> disable(@PathVariable Long id) {
        Optional<Seat> seatOpt = seatRepository.findById(id);
        if (seatOpt.isEmpty()) {
            return Result.error("座位不存在");
        }

        Seat seat = seatOpt.get();
        seat.setEnabled(false);
        seatRepository.save(seat);

        return Result.success(convertToDTO(seat));
    }

    @PutMapping("/{id}/enable")
    public Result<SeatDTO> enable(@PathVariable Long id) {
        Optional<Seat> seatOpt = seatRepository.findById(id);
        if (seatOpt.isEmpty()) {
            return Result.error("座位不存在");
        }

        Seat seat = seatOpt.get();
        seat.setEnabled(true);
        seatRepository.save(seat);

        return Result.success(convertToDTO(seat));
    }

    private SeatDTO convertToDTO(Seat seat) {
        SeatDTO dto = new SeatDTO();
        dto.setId(seat.getId());
        dto.setSeatNumber(seat.getSeatNumber());
        dto.setTableNum(seat.getTableNum());
        dto.setSide(seat.getSide());
        dto.setEnabled(seat.getEnabled());
        return dto;
    }
}
