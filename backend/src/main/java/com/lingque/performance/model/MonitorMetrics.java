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
@Table(name = "monitor_metrics")
public class MonitorMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "test_uuid", nullable = false)
    private String testUuid;

    @Column(name = "timestamp")
    private LocalDateTime timestamp;

    @Column(name = "cpu_usage")
    private Double cpuUsage;

    @Column(name = "memory_used")
    private Double memoryUsed;

    @Column(name = "gc_count")
    private Long gcCount;

    @Column(name = "gc_time")
    private Long gcTime;
}
