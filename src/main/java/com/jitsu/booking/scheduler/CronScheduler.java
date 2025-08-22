package com.jitsu.booking.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class CronScheduler {
    private static final Logger log = LoggerFactory.getLogger(CronScheduler.class);
    private static final CronScheduler INSTANCE = new CronScheduler();
    private final ScheduledExecutorService scheduler;
    public final int NUMBER_OF_THREADS = 2;

    private CronScheduler() {
        this.scheduler = Executors.newScheduledThreadPool(NUMBER_OF_THREADS);
    }

    public static CronScheduler getInstance() {
        return INSTANCE;
    }

    public void scheduleWithDelay(Runnable task, long initialDelay, long delay, TimeUnit unit) {
        if (scheduler.isShutdown()) {
            throw new IllegalStateException("Scheduler has been shut down.");
        }
        scheduler.scheduleWithFixedDelay(task, initialDelay, delay, unit);
    }
    public void shutdown() {
        log.info("Shutting down the scheduler...");
        scheduler.shutdown();
        try {
            // Wait for currently executing tasks to finish
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
        log.info("Scheduler shut down.");
    }
}
