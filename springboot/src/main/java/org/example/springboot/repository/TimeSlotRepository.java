package org.example.springboot.repository;

import org.example.springboot.entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    List<TimeSlot> findByEnabledTrueOrderByStartTimeAsc();
}
