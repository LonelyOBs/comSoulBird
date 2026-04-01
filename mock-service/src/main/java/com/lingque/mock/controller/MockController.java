package com.lingque.mock.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class MockController {

    private final Random random = new Random();

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "ok");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/hello")
    public ResponseEntity<Map<String, Object>> hello(
            @RequestParam(required = false, defaultValue = "0") Integer delayMs,
            @RequestParam(required = false, defaultValue = "0") Integer errorRate) {
        
        simulateDelay(delayMs);
        
        if (shouldSimulateError(errorRate)) {
            log.warn("Simulating error response");
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Internal Server Error");
            error.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.status(500).body(error);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Hello from Mock Service!");
        response.put("timestamp", System.currentTimeMillis());
        response.put("data", generateRandomData());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/echo")
    public ResponseEntity<Map<String, Object>> echo(
            @RequestBody(required = false) Map<String, Object> body,
            @RequestParam(required = false, defaultValue = "0") Integer delayMs,
            @RequestParam(required = false, defaultValue = "0") Integer errorRate) {
        
        simulateDelay(delayMs);
        
        if (shouldSimulateError(errorRate)) {
            log.warn("Simulating error response");
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Internal Server Error");
            error.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.status(500).body(error);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("echo", body != null ? body : "No body provided");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/compute")
    public ResponseEntity<Map<String, Object>> compute(
            @RequestParam(required = false, defaultValue = "1000") Integer iterations,
            @RequestParam(required = false, defaultValue = "0") Integer delayMs,
            @RequestParam(required = false, defaultValue = "0") Integer errorRate) {
        
        simulateDelay(delayMs);
        
        if (shouldSimulateError(errorRate)) {
            log.warn("Simulating error response");
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Internal Server Error");
            error.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.status(500).body(error);
        }
        
        long startTime = System.currentTimeMillis();
        double result = 0;
        for (int i = 0; i < iterations; i++) {
            result += Math.sqrt(i) * Math.sin(i);
        }
        long computationTime = System.currentTimeMillis() - startTime;
        
        Map<String, Object> response = new HashMap<>();
        response.put("result", result);
        response.put("iterations", iterations);
        response.put("computationTimeMs", computationTime);
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }

    private void simulateDelay(int delayMs) {
        if (delayMs > 0) {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        } else if (delayMs < 0) {
            int randomDelay = ThreadLocalRandom.current().nextInt(0, Math.abs(delayMs) + 1);
            try {
                Thread.sleep(randomDelay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private boolean shouldSimulateError(int errorRate) {
        if (errorRate <= 0) {
            return false;
        }
        return random.nextInt(100) < errorRate;
    }

    private Map<String, Object> generateRandomData() {
        Map<String, Object> data = new HashMap<>();
        data.put("randomNumber", random.nextInt(1000));
        data.put("randomString", generateRandomString(10));
        data.put("timestamp", System.currentTimeMillis());
        return data;
    }

    private String generateRandomString(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
