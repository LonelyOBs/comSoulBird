package com.lingque.performance.service;

import com.lingque.performance.model.dto.PerformanceTestResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class JtlResultParser {

    public PerformanceTestResult parse(String jtlFilePath, String testUuid) throws IOException {
        File jtlFile = new File(jtlFilePath);
        if (!jtlFile.exists()) {
            throw new IOException("JTL file not found: " + jtlFilePath);
        }

        List<Double> responseTimes = new ArrayList<>();
        long totalRequests = 0;
        long errorRequests = 0;
        long startTime = Long.MAX_VALUE;
        long endTime = Long.MIN_VALUE;

        try (BufferedReader reader = new BufferedReader(new FileReader(jtlFile))) {
            String line;
            boolean isFirstLine = true;
            
            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length >= 10) {
                    try {
                        long timestamp = Long.parseLong(parts[0]);
                        double elapsed = Double.parseDouble(parts[1]);
                        boolean success = "true".equalsIgnoreCase(parts[7]);

                        totalRequests++;
                        responseTimes.add(elapsed);

                        if (!success) {
                            errorRequests++;
                        }

                        if (timestamp < startTime) {
                            startTime = timestamp;
                        }
                        if (timestamp + elapsed > endTime) {
                            endTime = (long) (timestamp + elapsed);
                        }
                    } catch (NumberFormatException e) {
                        log.warn("Failed to parse line: {}", line);
                    }
                }
            }
        }

        Collections.sort(responseTimes);

        long testDurationMs = endTime - startTime;
        double avgTps = testDurationMs > 0 ? (totalRequests * 1000.0) / testDurationMs : 0;
        double avgRt = responseTimes.isEmpty() ? 0 : responseTimes.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double errorRate = totalRequests > 0 ? (errorRequests * 100.0) / totalRequests : 0;

        double p90Rt = calculatePercentile(responseTimes, 90);
        double p95Rt = calculatePercentile(responseTimes, 95);
        double p99Rt = calculatePercentile(responseTimes, 99);

        log.info("Parsed JTL result - Total: {}, Errors: {}, TPS: {}, Avg RT: {}, Error Rate: {}%",
                totalRequests, errorRequests, String.format("%.2f", avgTps),
                String.format("%.2f", avgRt), String.format("%.2f", errorRate));

        return PerformanceTestResult.builder()
                .testUuid(testUuid)
                .totalRequests(totalRequests)
                .errorRequests(errorRequests)
                .avgTps(avgTps)
                .avgRt(avgRt)
                .p90Rt(p90Rt)
                .p95Rt(p95Rt)
                .p99Rt(p99Rt)
                .errorRate(errorRate)
                .testDurationMs(testDurationMs)
                .responseTimes(responseTimes)
                .build();
    }

    private double calculatePercentile(List<Double> sortedValues, int percentile) {
        if (sortedValues.isEmpty()) {
            return 0;
        }
        int index = (int) Math.ceil(percentile / 100.0 * sortedValues.size()) - 1;
        return sortedValues.get(Math.max(0, Math.min(index, sortedValues.size() - 1)));
    }
}
