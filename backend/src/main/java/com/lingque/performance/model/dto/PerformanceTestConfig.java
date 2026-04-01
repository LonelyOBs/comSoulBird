package com.lingque.performance.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceTestConfig {
    private String testName;
    private HttpRequestConfig httpRequest;
    private ConcurrencyConfig concurrency;
    private String prometheusUrl;
}
