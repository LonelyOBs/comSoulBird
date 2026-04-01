package com.lingque.performance.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lingque.performance.model.MonitorMetrics;
import com.lingque.performance.model.dto.PerformanceTestConfig;
import com.lingque.performance.model.dto.PerformanceTestResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
public class ReportGenerator {

    @Autowired
    private PrometheusMetricsCollector metricsCollector;

    @Autowired
    private ObjectMapper objectMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String generateMarkdownReport(String testUuid, PerformanceTestConfig config, 
                                          PerformanceTestResult result) {
        StringBuilder report = new StringBuilder();
        
        writeHeader(report, config, result);
        writeTestConfig(report, config);
        writePerformanceSummary(report, result);
        writeResponseTimeDistribution(report, result);
        writeMonitorMetrics(report, testUuid);
        writeBottleneckAnalysis(report, result);
        
        log.info("Generated Markdown report for test: {}", testUuid);
        return report.toString();
    }

    private void writeHeader(StringBuilder report, PerformanceTestConfig config, PerformanceTestResult result) {
        report.append("# 灵雀性能压测报告\n\n");
        report.append("## 基本信息\n\n");
        report.append("| 项目 | 内容 |\n");
        report.append("|------|------|\n");
        report.append("| 测试名称 | ").append(config.getTestName()).append(" |\n");
        report.append("| 测试时间 | ").append(LocalDateTime.now().format(DATE_FORMATTER)).append(" |\n");
        report.append("| 测试时长 | ").append(formatDuration(result.getTestDurationMs())).append(" |\n");
        report.append("| 工具版本 | 灵雀性能压测助手 v1.0.0 |\n\n");
    }

    private void writeTestConfig(StringBuilder report, PerformanceTestConfig config) {
        report.append("## 压测配置\n\n");
        
        report.append("### HTTP请求配置\n\n");
        report.append("| 参数 | 值 |\n");
        report.append("|------|-----|\n");
        report.append("| URL | ").append(config.getHttpRequest().getUrl()).append(" |\n");
        report.append("| Method | ").append(config.getHttpRequest().getMethod()).append(" |\n");
        report.append("| 连接超时 | ").append(config.getHttpRequest().getConnectTimeout()).append("ms |\n");
        report.append("| 响应超时 | ").append(config.getHttpRequest().getResponseTimeout()).append("ms |\n\n");

        report.append("### 并发配置\n\n");
        report.append("| 参数 | 值 |\n");
        report.append("|------|-----|\n");
        report.append("| 并发线程数 | ").append(config.getConcurrency().getThreadCount()).append(" |\n");
        report.append("| Ramp-up时间 | ").append(config.getConcurrency().getRampUpSeconds()).append("s |\n");
        report.append("| 循环次数 | ").append(config.getConcurrency().getLoopCount()).append(" |\n");
        report.append("| 启动模式 | ").append(config.getConcurrency().isInstantStart() ? "瞬时启动" : "渐进式启动").append(" |\n\n");
    }

    private void writePerformanceSummary(StringBuilder report, PerformanceTestResult result) {
        report.append("## 性能指标汇总\n\n");
        report.append("| 指标 | 值 |\n");
        report.append("|------|-----|\n");
        report.append("| **总请求数** | **").append(result.getTotalRequests()).append("** |\n");
        report.append("| **错误请求数** | **").append(result.getErrorRequests()).append("** |\n");
        report.append("| **平均TPS** | **").append(String.format("%.2f", result.getAvgTps())).append("** |\n");
        report.append("| **平均响应时间** | **").append(String.format("%.2f", result.getAvgRt())).append("ms** |\n");
        report.append("| **P90响应时间** | **").append(String.format("%.2f", result.getP90Rt())).append("ms** |\n");
        report.append("| **P95响应时间** | **").append(String.format("%.2f", result.getP95Rt())).append("ms** |\n");
        report.append("| **P99响应时间** | **").append(String.format("%.2f", result.getP99Rt())).append("ms** |\n");
        report.append("| **错误率** | **").append(String.format("%.2f", result.getErrorRate())).append("%** |\n\n");
    }

    private void writeResponseTimeDistribution(StringBuilder report, PerformanceTestResult result) {
        report.append("## 响应时间分布\n\n");
        
        if (result.getResponseTimes() != null && !result.getResponseTimes().isEmpty()) {
            List<Double> times = result.getResponseTimes();
            
            int lt100 = 0, lt500 = 0, lt1000 = 0, lt3000 = 0, gt3000 = 0;
            for (double rt : times) {
                if (rt < 100) lt100++;
                else if (rt < 500) lt500++;
                else if (rt < 1000) lt1000++;
                else if (rt < 3000) lt3000++;
                else gt3000++;
            }
            
            report.append("| 响应时间区间 | 请求数 | 占比 |\n");
            report.append("|--------------|--------|------|\n");
            report.append("| < 100ms | ").append(lt100).append(" | ").append(String.format("%.1f", (lt100 * 100.0 / times.size()))).append("% |\n");
            report.append("| 100ms ~ 500ms | ").append(lt500).append(" | ").append(String.format("%.1f", (lt500 * 100.0 / times.size()))).append("% |\n");
            report.append("| 500ms ~ 1000ms | ").append(lt1000).append(" | ").append(String.format("%.1f", (lt1000 * 100.0 / times.size()))).append("% |\n");
            report.append("| 1000ms ~ 3000ms | ").append(lt3000).append(" | ").append(String.format("%.1f", (lt3000 * 100.0 / times.size()))).append("% |\n");
            report.append("| > 3000ms | ").append(gt3000).append(" | ").append(String.format("%.1f", (gt3000 * 100.0 / times.size()))).append("% |\n\n");
        } else {
            report.append("*暂无响应时间分布数据*\n\n");
        }
    }

    private void writeMonitorMetrics(StringBuilder report, String testUuid) {
        report.append("## 监控指标\n\n");
        
        List<MonitorMetrics> metrics = metricsCollector.getMetricsForTest(testUuid);
        
        if (metrics != null && !metrics.isEmpty()) {
            double avgCpu = metrics.stream().mapToDouble(MonitorMetrics::getCpuUsage).average().orElse(0);
            double maxCpu = metrics.stream().mapToDouble(MonitorMetrics::getCpuUsage).max().orElse(0);
            double avgMemory = metrics.stream().mapToDouble(MonitorMetrics::getMemoryUsed).average().orElse(0);
            double maxMemory = metrics.stream().mapToDouble(MonitorMetrics::getMemoryUsed).max().orElse(0);
            long totalGc = metrics.stream().mapToLong(MonitorMetrics::getGcCount).sum();
            long totalGcTime = metrics.stream().mapToLong(MonitorMetrics::getGcTime).sum();
            
            report.append("| 指标 | 平均值 | 最大值 |\n");
            report.append("|------|--------|--------|\n");
            report.append("| CPU使用率 | ").append(String.format("%.1f", avgCpu)).append("% | ").append(String.format("%.1f", maxCpu)).append("% |\n");
            report.append("| 内存使用量 | ").append(String.format("%.1f", avgMemory)).append("MB | ").append(String.format("%.1f", maxMemory)).append("MB |\n");
            report.append("| GC次数 | - | ").append(totalGc).append(" |\n");
            report.append("| GC耗时 | - | ").append(totalGcTime).append("ms |\n\n");
        } else {
            report.append("*暂无监控指标数据*\n\n");
        }
    }

    private void writeBottleneckAnalysis(StringBuilder report, PerformanceTestResult result) {
        report.append("## 瓶颈分析建议\n\n");
        
        List<String> suggestions = new java.util.ArrayList<>();
        
        if (result.getErrorRate() > 5) {
            suggestions.add("- 错误率过高（" + String.format("%.1f", result.getErrorRate()) + "%），建议检查服务稳定性和错误日志");
        }
        
        if (result.getAvgRt() > 1000) {
            suggestions.add("- 平均响应时间过长（" + String.format("%.0f", result.getAvgRt()) + "ms），建议优化业务逻辑或数据库查询");
        }
        
        if (result.getP99Rt() > 3000) {
            suggestions.add("- P99响应时间过高（" + String.format("%.0f", result.getP99Rt()) + "ms），存在长尾问题，建议优化慢查询或增加缓存");
        }
        
        if (suggestions.isEmpty()) {
            suggestions.add("- 性能表现良好，未发现明显瓶颈");
        }
        
        for (String suggestion : suggestions) {
            report.append(suggestion).append("\n");
        }
        
        report.append("\n---\n\n");
        report.append("*报告生成时间: ").append(LocalDateTime.now().format(DATE_FORMATTER)).append("*\n");
    }

    private String formatDuration(long ms) {
        long seconds = ms / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        
        if (hours > 0) {
            return String.format("%dh %dm %ds", hours, minutes % 60, seconds % 60);
        } else if (minutes > 0) {
            return String.format("%dm %ds", minutes, seconds % 60);
        } else {
            return String.format("%ds", seconds);
        }
    }
}
