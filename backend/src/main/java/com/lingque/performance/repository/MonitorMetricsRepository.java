package com.lingque.performance.repository;

import com.lingque.performance.model.MonitorMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MonitorMetricsRepository extends JpaRepository<MonitorMetrics, Long> {

    List<MonitorMetrics> findByTestUuidOrderByTimestampAsc(String testUuid);
}
