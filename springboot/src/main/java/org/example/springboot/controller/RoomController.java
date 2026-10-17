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

/**
 * 自习室模块控制器 - 处理自习室相关的REST API请求
 * 核心功能：自习室查询、座位查询
 */
@RestController
@RequestMapping("/api/room")
public class RoomController {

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
     * 获取所有自习室列表
     * 用于用户端展示可选的自习室
     *
     * @return 所有自习室的DTO列表
     */
    @GetMapping("/list")
    public Result<List<RoomDTO>> list() {
        // 查询所有自习室
        List<Room> rooms = roomRepository.findAll();
        // 转换为DTO列表
        List<RoomDTO> dtoList = rooms.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    /**
     * 根据ID获取单个自习室详情
     *
     * @param id 自习室数据库ID
     * @return 自习室详细信息
     */
    @GetMapping("/{id}")
    public Result<RoomDTO> get(@PathVariable Long id) {
        // 查询自习室
        Optional<Room> roomOpt = roomRepository.findById(id);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }
        return Result.success(convertToDTO(roomOpt.get()));
    }

    /**
     * 获取指定自习室在指定日期可用的座位ID列表
     * 用于用户端预约时展示可选座位
     *
     * @param id    自习室ID（roomId格式）
     * @param date  查询日期（格式：YYYY-MM-DD）
     * @return 可用座位的ID列表
     */
    @GetMapping("/{id}/seats")
    public Result<List<Long>> getSeats(@PathVariable String id, @RequestParam String date) {
        // ========== Step 1: 查询自习室 ==========
        Optional<Room> roomOpt = roomRepository.findByRoomId(id);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }
        Room room = roomOpt.get();

        // ========== Step 2: 解析日期 ==========
        LocalDate localDate = LocalDate.parse(date);

        // ========== Step 3: 查询可用座位 ==========
        // 调用Repository方法获取该日期该自习室的所有可用座位
        List<Seat> availableSeats = seatRepository.findAvailableSeatsByRoomAndDate(room, localDate);

        // ========== Step 4: 提取座位ID列表 ==========
        // 只返回座位ID供前端使用
        List<Long> seatIds = availableSeats.stream()
                .map(Seat::getId)
                .collect(Collectors.toList());

        return Result.success(seatIds);
    }

    /**
     * 创建自习室（管理员功能）
     *
     * @param dto 自习室信息（包含id、name、totalSeats、description）
     * @return 创建的自习室DTO
     */
    @PostMapping("/create")
    public Result<RoomDTO> create(@RequestBody RoomDTO dto) {
        // 创建自习室实体
        Room room = new Room();
        room.setRoomId(dto.getId());
        room.setName(dto.getName());
        room.setTotalSeats(dto.getTotalSeats());
        room.setDescription(dto.getDescription());

        // 保存到数据库
        roomRepository.save(room);
        return Result.success(convertToDTO(room));
    }

    /**
     * 更新自习室信息（管理员功能）
     *
     * @param id  自习室数据库ID
     * @param dto 更新后的自习室信息
     * @return 更新后的自习室DTO
     */
    @PutMapping("/{id}")
    public Result<RoomDTO> update(@PathVariable Long id, @RequestBody RoomDTO dto) {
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

        // 保存更改
        roomRepository.save(room);
        return Result.success(convertToDTO(room));
    }

    /**
     * 删除自习室（管理员功能）
     *
     * @param id 自习室数据库ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        // 检查自习室是否存在
        if (!roomRepository.existsById(id)) {
            return Result.error("自习室不存在");
        }

        // 删除自习室
        roomRepository.deleteById(id);
        return Result.success();
    }

    /**
     * 自习室实体转DTO工具方法
     *
     * @param room 自习室实体
     * @return 自习室DTO
     */
    private RoomDTO convertToDTO(Room room) {
        RoomDTO dto = new RoomDTO();
        dto.setId(room.getRoomId());
        dto.setName(room.getName());
        dto.setTotalSeats(room.getTotalSeats());
        dto.setDescription(room.getDescription());
        return dto;
    }
}
