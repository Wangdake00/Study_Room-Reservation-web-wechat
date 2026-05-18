package org.example.springboot.repository;

import org.example.springboot.entity.PointRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PointRecordRepository extends JpaRepository<PointRecord, Long> {
    List<PointRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
}