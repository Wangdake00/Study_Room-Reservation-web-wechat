package org.example.springboot.repository;

import org.example.springboot.entity.ViolationRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ViolationRecordRepository extends JpaRepository<ViolationRecord, Long> {

    List<ViolationRecord> findAllByOrderByCreatedAtDesc();

    List<ViolationRecord> findByUserIdOrderByCreatedAtDesc(Long userId);

    long countByUserId(Long userId);

    long countByStatus(String status);
}
