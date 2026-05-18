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
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUser(User user);
    List<Reservation> findByUserOrderByCreatedAtDesc(User user);

    @Query("SELECT r FROM Reservation r WHERE r.user = :user AND r.status = :status ORDER BY r.createdAt DESC")
    List<Reservation> findByUserAndStatusOrderByCreatedAtDesc(@Param("user") User user, @Param("status") String status);

    List<Reservation> findByRoomAndDate(Room room, LocalDate date);

    @Query("SELECT r FROM Reservation r WHERE r.room = :room AND r.date = :date AND r.status IN ('confirmed', 'checkedin')")
    List<Reservation> findActiveReservationsByRoomAndDate(@Param("room") Room room, @Param("date") LocalDate date);

    boolean existsBySeatAndDateAndStatusIn(Seat seat, LocalDate date, List<String> statuses);

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.user = :user AND r.date = :date AND r.status IN ('confirmed', 'checkedin')")
    long countByUserAndDateAndStatusIn(@Param("user") User user, @Param("date") LocalDate date);
}
