package org.example.springboot.repository;

import org.example.springboot.entity.DailyCheckIn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface DailyCheckInRepository extends JpaRepository<DailyCheckIn, Long> {
    Optional<DailyCheckIn> findByUserIdAndDate(Long userId, LocalDate date);
    
    boolean existsByUserIdAndDate(Long userId, LocalDate date);
    
    @Query("SELECT COUNT(d) > 0 FROM DailyCheckIn d WHERE d.user.username = :username AND d.date = :date")
    boolean existsByUsernameAndDate(@Param("username") String username, @Param("date") LocalDate date);
}
