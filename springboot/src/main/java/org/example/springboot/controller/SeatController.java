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

/**
 * 座位模块控制器 - 处理座位相关的REST API请求
 * 核心功能：座位列表查询、座位状态查询、座位管理
 */
@RestController
@RequestMapping("/api/seat")
public class SeatController {

    /**
     * 座位数据访问层
     */
    @Autowired
    private SeatRepository seatRepository;

    /**
     * 自习室数据访问层
     */
    @Autowired
    private RoomRepository roomRepository;

    /**
     * 获取指定自习室的座位列表
     *
     * @param roomId 自习室ID（roomId格式）
     * @param date   查询日期（格式：YYYY-MM-DD）
     * @return 该自习室的所有座位DTO列表
     */
    @GetMapping("/list")
    public Result<List<SeatDTO>> list(@RequestParam String roomId, @RequestParam String date) {
        // ========== Step 1: 查询自习室 ==========
        Optional<Room> roomOpt = roomRepository.findByRoomId(roomId);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }
        Room room = roomOpt.get();

        // ========== Step 2: 查询座位列表 ==========
        List<Seat> seats = seatRepository.findByRoom(room);

        // ========== Step 3: 转换为DTO ==========
        List<SeatDTO> dtoList = seats.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return Result.success(dtoList);
    }

    /**
     * 获取指定自习室指定日期的座位统计信息
     * 返回总数、可用数、已预约数
     *
     * @param roomId 自习室ID
     * @param date   查询日期
     * @return 座位统计信息（total、available、booked）
     */
    @GetMapping("/status")
    public Result<Map<String, Object>> getStatus(@RequestParam String roomId, @RequestParam String date) {
        // ========== Step 1: 查询自习室 ==========
        Optional<Room> roomOpt = roomRepository.findByRoomId(roomId);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }
        Room room = roomOpt.get();

        // ========== Step 2: 解析日期 ==========
        LocalDate localDate = LocalDate.parse(date);

        // ========== Step 3: 查询座位数据 ==========
        List<Seat> allSeats = seatRepository.findByRoom(room);  // 所有座位
        List<Seat> availableSeats = seatRepository.findAvailableSeatsByRoomAndDate(room, localDate);  // 可用座位

        // ========== Step 4: 组装统计数据 ==========
        Map<String, Object> result = new HashMap<>();
        result.put("total", allSeats.size());                    // 总座位数
        result.put("available", availableSeats.size());         // 可用座位数
        result.put("booked", allSeats.size() - availableSeats.size());  // 已预约座位数

        return Result.success(result);
    }

    /**
     * 获取指定自习室指定日期的详细座位状态
     * 返回每个座位的详细状态（座位号、状态）
     *
     * @param roomId 自习室ID
     * @param date   查询日期
     * @return 每个座位的详细状态列表
     */
    @GetMapping("/detailed-status")
    public Result<List<Map<String, Object>>> getDetailedStatus(@RequestParam String roomId, @RequestParam String date) {
        // ========== Step 1: 查询自习室 ==========
        Optional<Room> roomOpt = roomRepository.findByRoomId(roomId);
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }
        Room room = roomOpt.get();

        // ========== Step 2: 解析日期 ==========
        LocalDate localDate = LocalDate.parse(date);

        // ========== Step 3: 查询座位数据 ==========
        List<Seat> allSeats = seatRepository.findByRoom(room);  // 所有座位
        List<Seat> availableSeats = seatRepository.findAvailableSeatsByRoomAndDate(room, localDate);  // 可用座位

        // ========== Step 4: 生成每个座位的详细状态 ==========
        List<Map<String, Object>> statusList = allSeats.stream()
                .map(seat -> {
                    Map<String, Object> status = new HashMap<>();
                    status.put("seatNumber", Integer.parseInt(seat.getSeatNumber()));  // 座位号
                    // 判断是否可用：可用座位列表中包含则为available，否则为booked
                    boolean isAvailable = availableSeats.contains(seat);
                    status.put("status", isAvailable ? "available" : "booked");
                    return status;
                })
                .collect(Collectors.toList());

        return Result.success(statusList);
    }

    /**
     * 创建座位（管理员功能）
     *
     * @param request 座位信息（包含roomId、seatNumber、tableNum、side）
     * @return 创建的座位DTO
     */
    @PostMapping("/create")
    public Result<SeatDTO> create(@RequestBody CreateSeatRequest request) {
        // ========== Step 1: 查询自习室 ==========
        Optional<Room> roomOpt = roomRepository.findByRoomId(request.getRoomId());
        if (roomOpt.isEmpty()) {
            return Result.error("自习室不存在");
        }

        // ========== Step 2: 创建座位实体 ==========
        Seat seat = new Seat();
        seat.setSeatNumber(request.getSeatNumber());  // 座位号
        seat.setRoom(roomOpt.get());                   // 所属自习室
        seat.setTableNum(request.getTableNum());       // 桌号
        seat.setSide(request.getSide());               // 位置（靠窗/靠墙等）
        seat.setEnabled(true);                         // 默认启用

        // ========== Step 3: 保存并返回 ==========
        seatRepository.save(seat);
        return Result.success(convertToDTO(seat));
    }

    /**
     * 删除座位（管理员功能）
     *
     * @param id 座位数据库ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        // 检查座位是否存在
        if (!seatRepository.existsById(id)) {
            return Result.error("座位不存在");
        }

        // 删除座位
        seatRepository.deleteById(id);
        return Result.success();
    }

    /**
     * 禁用座位（管理员功能）
     * 用于临时关闭某个座位进行维护
     *
     * @param id 座位数据库ID
     * @return 更新后的座位DTO
     */
    @PutMapping("/{id}/disable")
    public Result<SeatDTO> disable(@PathVariable Long id) {
        // 查询座位
        Optional<Seat> seatOpt = seatRepository.findById(id);
        if (seatOpt.isEmpty()) {
            return Result.error("座位不存在");
        }

        // 设置为禁用
        Seat seat = seatOpt.get();
        seat.setEnabled(false);
        seatRepository.save(seat);

        return Result.success(convertToDTO(seat));
    }

    /**
     * 启用座位（管理员功能）
     * 用于重新开放被禁用的座位
     *
     * @param id 座位数据库ID
     * @return 更新后的座位DTO
     */
    @PutMapping("/{id}/enable")
    public Result<SeatDTO> enable(@PathVariable Long id) {
        // 查询座位
        Optional<Seat> seatOpt = seatRepository.findById(id);
        if (seatOpt.isEmpty()) {
            return Result.error("座位不存在");
        }

        // 设置为启用
        Seat seat = seatOpt.get();
        seat.setEnabled(true);
        seatRepository.save(seat);

        return Result.success(convertToDTO(seat));
    }

    /**
     * 座位实体转DTO工具方法
     *
     * @param seat 座位实体
     * @return 座位DTO
     */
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
