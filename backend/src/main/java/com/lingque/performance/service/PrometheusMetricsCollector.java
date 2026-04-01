package com.lingque.performance.service;

import com.lingque.performance.model.MonitorMetrics;
import com.lingque.performance.repository.MonitorMetricsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class PrometheusMetricsCollector {

    @Autowired
    private MonitorMetricsRepository monitorMetricsRepository;

    @Value("${prometheus.poll.interval:5000}")
    private long pollIntervalMs;

    private final RestTemplate restTemplate = new RestTemplate();
    private final Map<String, ScheduledExecutorService> schedulers = new java.util.concurrent.ConcurrentHashMap<>();

    public void startCollecting(String testUuid, String prometheusUrl) {
        if (prometheusUrl == null || prometheusUrl.isEmpty()) {
            log.warn("Prometheus URL not provided, skipping metrics collection");
            return;
        }

        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        schedulers.put(testUuid, scheduler);

        scheduler.scheduleAtFixedRate(() -> {
            try {
                collectAndSaveMetrics(testUuid, prometheusUrl);
            } catch (Exception e) {
                log.error("Failed to collect metrics for test {}", testUuid, e);
            }
        }, 0, pollIntervalMs, TimeUnit.MILLISECONDS);

        log.info("Started metrics collection for test: {}", testUuid);
    }

    public void stopCollecting(String testUuid) {
        ScheduledExecutorService scheduler = schedulers.remove(testUuid);
        if (scheduler != null) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
            log.info("Stopped metrics collection for test: {}", testUuid);
        }
    }

    private void collectAndSaveMetrics(String testUuid, String prometheusUrl) {
        MonitorMetrics metrics = new MonitorMetrics();
        metrics.setTestUuid(testUuid);
        metrics.setTimestamp(LocalDateTime.ofInstant(Instant.ofEpochMilli(System.currentTimeMillis()), ZoneId.systemDefault()));

        try {
            String cpuUsage = queryPrometheus(prometheusUrl, "sum(rate(container_cpu_usage_seconds_total[1m])) * 100");
            String memoryUsed = queryPrometheus(prometheusUrl, "container_memory_usage_bytes / 1024 / 1024");
            String gcCount = queryPrometheus(prometheusUrl, "increase(jvm_gc_pause_seconds_count[1m])");
            String gcTime = queryPrometheus(prometheusUrl, "increase(jvm_gc_pause_seconds_sum[1m]) * 1000");

            metrics.setCpuUsage(parseMetricValue(cpuUsage));
            metrics.setMemoryUsed(parseMetricValue(memoryUsed));
            metrics.setGcCount((long) parseMetricValue(gcCount));
            metrics.setGcTime((long) parseMetricValue(gcTime));

        } catch (Exception e) {
            log.warn("Failed to query Prometheus, using default values", e);
            metrics.setCpuUsage(0.0);
            metrics.setMemoryUsed(0.0);
            metrics.setGcCount(0L);
            metrics.setGcTime(0L);
        }

        monitorMetricsRepository.save(metrics);
        log.debug("Collected metrics for test {}: CPU={}%, Memory={}MB", 
                testUuid, metrics.getCpuUsage(), metrics.getMemoryUsed());
    }

    private String queryPrometheus(String prometheusUrl, String query) {
        String url = prometheusUrl + "/api/v1/query?query=" + java.net.URLEncoder.encode(query, java.nio.charset.StandardCharsets.UTF_8);
        try {
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response != null && "success".equals(response.get("status"))) {
                Map<String, Object> data = (Map<String, Object>) response.get("data");
                List<Map<String, Object>> results = (List<Map<String, Object>>) data.get("result");
                if (results != null && !results.isEmpty()) {
                    Map<String, Object> result = results.get(0);
                    List<Object> value = (List<Object>) result.get("value");
                    if (value != null && value.size() >= 2) {
                        return value.get(1).toString();
                    }
                }
            }
        } catch (Exception e) {
            log.debug("Prometheus query failed: {}", query, e);
        }
        return "0";
    }

    private double parseMetricValue(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public List<MonitorMetrics> getMetricsForTest(String testUuid) {
        return monitorMetricsRepository.findByTestUuidOrderByTimestampAsc(testUuid);
    }
}
