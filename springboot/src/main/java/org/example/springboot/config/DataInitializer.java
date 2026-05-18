package org.example.springboot.config;

import org.example.springboot.entity.Room;
import org.example.springboot.entity.Seat;
import org.example.springboot.entity.User;
import org.example.springboot.repository.RoomRepository;
import org.example.springboot.repository.SeatRepository;
import org.example.springboot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Override
    public void run(String... args) {
        initAdminUser();
        initRoomsAndSeats();
    }

    private void initAdminUser() {
        Optional<User> adminOpt = userRepository.findByUsername("admin");
        if (adminOpt.isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setRole("ADMIN");
            admin.setPoints(100);
            userRepository.save(admin);
            System.out.println("Admin user created: admin/admin123");
        }

        Optional<User> userOpt = userRepository.findByUsername("user");
        if (userOpt.isEmpty()) {
            User user = new User();
            user.setUsername("user");
            user.setPassword("user123");
            user.setRole("USER");
            user.setPoints(10);
            userRepository.save(user);
            System.out.println("Test user created: user/user123");
        }
    }

    private void initRoomsAndSeats() {
        Optional<Room> roomAOpt = roomRepository.findByRoomId("roomA");
        Room roomA;
        if (roomAOpt.isEmpty()) {
            roomA = new Room();
            roomA.setRoomId("roomA");
            roomA.setName("自习室A");
            roomA.setTotalSeats(40);
            roomA.setDescription("安静舒适的自习环境");
            roomA = roomRepository.save(roomA);
            System.out.println("Room A created");
        } else {
            roomA = roomAOpt.get();
        }

        Optional<Room> roomBOpt = roomRepository.findByRoomId("roomB");
        Room roomB;
        if (roomBOpt.isEmpty()) {
            roomB = new Room();
            roomB.setRoomId("roomB");
            roomB.setName("自习室B");
            roomB.setTotalSeats(40);
            roomB.setDescription("宽敞明亮的学习空间");
            roomB = roomRepository.save(roomB);
            System.out.println("Room B created");
        } else {
            roomB = roomBOpt.get();
        }

        long seatCountA = seatRepository.findByRoom(roomA).size();
        if (seatCountA == 0) {
            int seatNum = 1;
            for (int table = 1; table <= 5; table++) {
                for (int pos = 0; pos < 4; pos++) {
                    Seat seat = new Seat();
                    seat.setSeatNumber(String.valueOf(seatNum++));
                    seat.setRoom(roomA);
                    seat.setTableNum(table);
                    seat.setSide("top");
                    seat.setEnabled(true);
                    seatRepository.save(seat);
                }
                for (int pos = 0; pos < 4; pos++) {
                    Seat seat = new Seat();
                    seat.setSeatNumber(String.valueOf(seatNum++));
                    seat.setRoom(roomA);
                    seat.setTableNum(table);
                    seat.setSide("bottom");
                    seat.setEnabled(true);
                    seatRepository.save(seat);
                }
            }
            System.out.println("Seats for Room A created");
        }

        long seatCountB = seatRepository.findByRoom(roomB).size();
        if (seatCountB == 0) {
            int seatNum = 1;
            for (int table = 1; table <= 5; table++) {
                for (int pos = 0; pos < 4; pos++) {
                    Seat seat = new Seat();
                    seat.setSeatNumber(String.valueOf(seatNum++));
                    seat.setRoom(roomB);
                    seat.setTableNum(table);
                    seat.setSide("top");
                    seat.setEnabled(true);
                    seatRepository.save(seat);
                }
                for (int pos = 0; pos < 4; pos++) {
                    Seat seat = new Seat();
                    seat.setSeatNumber(String.valueOf(seatNum++));
                    seat.setRoom(roomB);
                    seat.setTableNum(table);
                    seat.setSide("bottom");
                    seat.setEnabled(true);
                    seatRepository.save(seat);
                }
            }
            System.out.println("Seats for Room B created");
        }
    }
}
