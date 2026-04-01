package com.lingque.performance.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConcurrencyConfig {
    private int threadCount;
    private int rampUpSeconds;
    private int loopCount;
    private boolean instantStart;
}
