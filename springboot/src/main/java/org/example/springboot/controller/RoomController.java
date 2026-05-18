package org.example.springboot.controller;

import org.example.springboot.dto.Result;
import org.example.springboot.dto.RoomDTO;
import org.example.springboot.entity.Room;
import org.example.springboot.entity.Seat;
import org.example.springboot.repository.RoomRepository;
import org.example.springboot.repository.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/room")
public class RoomController {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private SeatRepository seatRepository;

    @GetMapping("/list")
    public Result<List<RoomDTO>> list() {
        List<Room> rooms = roomRepository.findAll();
        List<RoomDTO> dtoList = rooms.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    @GetMapping("/{id}")
    public Result<RoomDTO> get(@PathVariable Long id) {
        Optional<Room> roomOpt = roomRepository.findById(id);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }
        return Result.success(convertToDTO(roomOpt.get()));
    }

    @GetMapping("/{id}/seats")
    public Result<List<Long>> getSeats(@PathVariable String id, @RequestParam String date) {
        Optional<Room> roomOpt = roomRepository.findByRoomId(id);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }

        Room room = roomOpt.get();
        LocalDate localDate = LocalDate.parse(date);

        List<Seat> availableSeats = seatRepository.findAvailableSeatsByRoomAndDate(room, localDate);
        List<Long> seatIds = availableSeats.stream()
                .map(Seat::getId)
                .collect(Collectors.toList());

        return Result.success(seatIds);
    }

    @PostMapping("/create")
    public Result<RoomDTO> create(@RequestBody RoomDTO dto) {
        Room room = new Room();
        room.setRoomId(dto.getId());
        room.setName(dto.getName());
        room.setTotalSeats(dto.getTotalSeats());
        room.setDescription(dto.getDescription());

        roomRepository.save(room);
        return Result.success(convertToDTO(room));
    }

    @PutMapping("/{id}")
    public Result<RoomDTO> update(@PathVariable Long id, @RequestBody RoomDTO dto) {
        Optional<Room> roomOpt = roomRepository.findById(id);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }

        Room room = roomOpt.get();
        room.setName(dto.getName());
        room.setTotalSeats(dto.getTotalSeats());
        room.setDescription(dto.getDescription());

        roomRepository.save(room);
        return Result.success(convertToDTO(room));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (!roomRepository.existsById(id)) {
            return Result.error("自习室不存在");
        }
        roomRepository.deleteById(id);
        return Result.success();
    }

    private RoomDTO convertToDTO(Room room) {
        RoomDTO dto = new RoomDTO();
        dto.setId(room.getRoomId());
        dto.setName(room.getName());
        dto.setTotalSeats(room.getTotalSeats());
        dto.setDescription(room.getDescription());
        return dto;
    }
}
