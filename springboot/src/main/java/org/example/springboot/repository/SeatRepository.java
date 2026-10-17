package org.example.springboot.repository;

import org.example.springboot.entity.Room;
import org.example.springboot.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByRoom(Room room);
    List<Seat> findByRoomAndEnabledTrue(Room room);

    @Query("SELECT s FROM Seat s JOIN FETCH s.room")
    List<Seat> findAllWithRoom();
    
    @Query("SELECT s FROM Seat s JOIN FETCH s.room WHERE s.room = :room")
    List<Seat> findByRoomWithRoom(Room room);

    @Query("SELECT s FROM Seat s WHERE s.room = :room AND s.enabled = true AND s.id NOT IN " +
           "(SELECT r.seat.id FROM Reservation r WHERE r.room = :room AND r.date = :date " +
           "AND r.status IN ('confirmed', 'checked_in'))")
    List<Seat> findAvailableSeatsByRoomAndDate(@Param("room") Room room, @Param("date") LocalDate date);

    @Query("SELECT s FROM Seat s WHERE s.room = :room AND s.seatNumber = :seatNumber")
    Optional<Seat> findByRoomAndSeatNumber(@Param("room") Room room, @Param("seatNumber") String seatNumber);

    /** FR-08 批量导入去重 */
    boolean existsByRoomAndSeatNumber(Room room, String seatNumber);
}
