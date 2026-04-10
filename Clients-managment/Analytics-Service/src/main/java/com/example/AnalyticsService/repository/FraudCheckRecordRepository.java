package com.example.AnalyticsService.repository;

import com.example.AnalyticsService.entity.FraudCheckRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FraudCheckRecordRepository extends JpaRepository<FraudCheckRecord, Long> {
    List<FraudCheckRecord> findAllByOrderByCheckedAtDesc();
}
