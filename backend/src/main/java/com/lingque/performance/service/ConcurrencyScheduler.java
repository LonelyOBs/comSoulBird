package com.lingque.performance.service;

import com.lingque.performance.model.dto.ConcurrencyConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class ConcurrencyScheduler {

    private final ConcurrentHashMap<String, AtomicLong> successCounter = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> errorCounter = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> startTimeMap = new ConcurrentHashMap<>();

    public void execute(String testUuid, ConcurrencyConfig config, Runnable task) throws InterruptedException {
        log.info("Starting concurrency test: {}, Threads: {}, Ramp-up: {}s, Instant: {}",
                testUuid, config.getThreadCount(), config.getRampUpSeconds(), config.isInstantStart());

        successCounter.put(testUuid, new AtomicLong(0));
        errorCounter.put(testUuid, new AtomicLong(0));
        startTimeMap.put(testUuid, System.currentTimeMillis());

        ExecutorService executorService = Executors.newFixedThreadPool(config.getThreadCount());
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch completeLatch = new CountDownLatch(config.getThreadCount() * config.getLoopCount());

        try {
            if (config.isInstantStart()) {
                executeInstantStart(config, executorService, startLatch, completeLatch, task, testUuid);
            } else {
                executeRampUp(config, executorService, completeLatch, task, testUuid);
            }

            boolean completed = completeLatch.await(1, TimeUnit.HOURS);
            if (!completed) {
                log.warn("Test timeout after 1 hour");
            }
        } finally {
            executorService.shutdown();
            executorService.awaitTermination(10, TimeUnit.SECONDS);
        }

        log.info("Concurrency test completed: {}, Success: {}, Errors: {}",
                testUuid, successCounter.get(testUuid).get(), errorCounter.get(testUuid).get());
    }

    private void executeInstantStart(ConcurrencyConfig config, ExecutorService executorService,
                                      CountDownLatch startLatch, CountDownLatch completeLatch,
                                      Runnable task, String testUuid) {
        for (int i = 0; i < config.getThreadCount(); i++) {
            final int threadIndex = i;
            executorService.submit(() -> {
                try {
                    startLatch.await();
                    for (int j = 0; j < config.getLoopCount(); j++) {
                        executeTask(task, testUuid);
                        completeLatch.countDown();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.error("Thread {} interrupted", threadIndex);
                }
            });
        }

        log.info("All threads ready, starting instant execution...");
        startLatch.countDown();
    }

    private void executeRampUp(ConcurrencyConfig config, ExecutorService executorService,
                                 CountDownLatch completeLatch, Runnable task, String testUuid)
            throws InterruptedException {
        long delayPerThread = config.getRampUpSeconds() > 0 
                ? (config.getRampUpSeconds() * 1000L) / config.getThreadCount() 
                : 0;

        for (int i = 0; i < config.getThreadCount(); i++) {
            final int threadIndex = i;
            executorService.submit(() -> {
                try {
                    for (int j = 0; j < config.getLoopCount(); j++) {
                        executeTask(task, testUuid);
                        completeLatch.countDown();
                    }
                } catch (Exception e) {
                    log.error("Thread {} error", threadIndex, e);
                }
            });

            if (i < config.getThreadCount() - 1 && delayPerThread > 0) {
                Thread.sleep(delayPerThread);
            }
        }
    }

    private void executeTask(Runnable task, String testUuid) {
        try {
            task.run();
            successCounter.get(testUuid).incrementAndGet();
        } catch (Exception e) {
            errorCounter.get(testUuid).incrementAndGet();
            log.debug("Task execution error", e);
        }
    }

    public long getSuccessCount(String testUuid) {
        AtomicLong counter = successCounter.get(testUuid);
        return counter != null ? counter.get() : 0;
    }

    public long getErrorCount(String testUuid) {
        AtomicLong counter = errorCounter.get(testUuid);
        return counter != null ? counter.get() : 0;
    }

    public long getTestDuration(String testUuid) {
        Long startTime = startTimeMap.get(testUuid);
        return startTime != null ? System.currentTimeMillis() - startTime : 0;
    }
}
