package com.lingque.performance.controller;

import com.lingque.performance.model.PerformanceReport;
import com.lingque.performance.model.dto.PerformanceTestConfig;
import com.lingque.performance.service.PerformanceTestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/tests")
@CrossOrigin(origins = "*")
public class PerformanceTestController {

    @Autowired
    private PerformanceTestService performanceTestService;

    @PostMapping
    public ResponseEntity<Map<String, String>> startTest(@RequestBody PerformanceTestConfig config) {
        try {
            log.info("Received test start request: {}", config.getTestName());
            String testUuid = performanceTestService.startTest(config);
            
            Map<String, String> response = new HashMap<>();
            response.put("testUuid", testUuid);
            response.put("message", "Test started successfully");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to start test", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/{testUuid}/status")
    public ResponseEntity<Map<String, Object>> getTestStatus(@PathVariable String testUuid) {
        PerformanceTestService.TestStatus status = performanceTestService.getTestStatus(testUuid);
        
        if (status == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Test not found");
            return ResponseEntity.notFound().build();
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("running", status.running);
        response.put("progress", status.progress);
        response.put("completedRequests", status.completedRequests);
        response.put("totalRequests", status.totalRequests);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{testUuid}/report")
    public ResponseEntity<PerformanceReport> getReport(@PathVariable String testUuid) {
        PerformanceReport report = performanceTestService.getReport(testUuid);
        
        if (report == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(report);
    }

    @GetMapping
    public ResponseEntity<List<PerformanceReport>> getAllReports() {
        List<PerformanceReport> reports = performanceTestService.getAllReports();
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/{testUuid}/report/markdown")
    public ResponseEntity<String> getMarkdownReport(@PathVariable String testUuid) {
        PerformanceReport report = performanceTestService.getReport(testUuid);
        
        if (report == null || report.getReportContent() == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok()
                .header("Content-Type", "text/markdown; charset=UTF-8")
                .body(report.getReportContent());
    }

    @DeleteMapping("/{testUuid}")
    public ResponseEntity<Map<String, Object>> deleteReport(@PathVariable String testUuid) {
        try {
            log.info("Received delete request for report: {}", testUuid);
            boolean deleted = performanceTestService.deleteReport(testUuid);
            
            Map<String, Object> response = new HashMap<>();
            if (deleted) {
                response.put("success", true);
                response.put("message", "Report deleted successfully");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Report not found");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            log.error("Failed to delete report", e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
