package org.example.springboot.controller;

import org.example.springboot.dto.Result;
import org.example.springboot.entity.Room;
import org.example.springboot.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 自习室查询（学生端）：预约页/空余座位页动态加载房间列表
 */
@RestController
@RequestMapping("/api/room")
public class RoomController {

    @Autowired
    private RoomRepository roomRepository;

    @GetMapping("/list")
    public Result<List<Room>> list() {
        return Result.success(roomRepository.findAll());
    }
}
