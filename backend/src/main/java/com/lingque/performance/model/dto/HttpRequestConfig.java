package com.lingque.performance.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HttpRequestConfig {
    private String url;
    private String method;
    private Map<String, String> headers;
    private String body;
    private int connectTimeout;
    private int responseTimeout;
}
