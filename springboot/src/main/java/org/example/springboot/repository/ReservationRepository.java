package org.example.springboot.repository;

import org.example.springboot.entity.Reservation;
import org.example.springboot.entity.Room;
import org.example.springboot.entity.Seat;
import org.example.springboot.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserOrderByCreatedAtDesc(User user);

    /** 按状态查询预约（自动签退用） */
    List<Reservation> findByStatus(String status);

    List<Reservation> findByRoomAndDate(Room room, LocalDate date);

    /** 指定房间指定日期的活跃预约（待签到/已签到），用于座位占用展示 */
    @Query("SELECT r FROM Reservation r WHERE r.room = :room AND r.date = :date AND r.status IN ('confirmed', 'checked_in')")
    List<Reservation> findActiveReservationsByRoomAndDate(@Param("room") Room room, @Param("date") LocalDate date);

    /** FR-15 时段冲突拦截：同一座位同一时段是否已有有效预约 */
    boolean existsBySeatAndDateAndSlotIdAndStatusIn(Seat seat, LocalDate date, Long slotId, List<String> statuses);

    /** FR-15 时段冲突拦截：同一学生同一时段是否已有有效预约 */
    boolean existsByUserAndDateAndSlotIdAndStatusIn(User user, LocalDate date, Long slotId, List<String> statuses);

    /** FR-10 每日限额统计 */
    long countByUserAndDateAndStatusIn(User user, LocalDate date, List<String> statuses);

    /** FR-06 兜底：签到截止已过仍待签到的预约 */
    List<Reservation> findByStatusAndCheckinDeadlineBefore(String status, LocalDateTime time);

    /** FR-07 提醒：即将到达签到截止且未提醒过的预约 */
    List<Reservation> findByStatusAndRemindSentFalseAndCheckinDeadlineBetween(String status, LocalDateTime start, LocalDateTime end);

    /** FR-13 统计：日期范围内的预约 */
    List<Reservation> findByDateBetween(LocalDate start, LocalDate end);

    long countByDateAndStatusIn(LocalDate date, List<String> statuses);

    long countByDateAndStatus(LocalDate date, String status);
}
