package com.lingque.performance.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "performance_report")
public class PerformanceReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "test_uuid", unique = true, nullable = false)
    private String testUuid;

    @Column(name = "test_config", columnDefinition = "TEXT")
    private String testConfig;

    @Column(name = "avg_tps")
    private Double avgTps;

    @Column(name = "avg_rt")
    private Double avgRt;

    @Column(name = "p90_rt")
    private Double p90Rt;

    @Column(name = "p95_rt")
    private Double p95Rt;

    @Column(name = "p99_rt")
    private Double p99Rt;

    @Column(name = "error_rate")
    private Double errorRate;

    @Column(name = "total_requests")
    private Long totalRequests;

    @Column(name = "error_requests")
    private Long errorRequests;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "report_content", columnDefinition = "TEXT")
    private String reportContent;
}
