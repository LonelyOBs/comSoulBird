package com.lingque.performance.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceTestResult {
    private String testUuid;
    private long totalRequests;
    private long errorRequests;
    private double avgTps;
    private double avgRt;
    private double p90Rt;
    private double p95Rt;
    private double p99Rt;
    private double errorRate;
    private long testDurationMs;
    private List<Double> responseTimes;
}
