package com.lingque.performance.repository;

import com.lingque.performance.model.PerformanceReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PerformanceReportRepository extends JpaRepository<PerformanceReport, Long> {

    Optional<PerformanceReport> findByTestUuid(String testUuid);

    List<PerformanceReport> findAllByOrderByCreateTimeDesc();
}
