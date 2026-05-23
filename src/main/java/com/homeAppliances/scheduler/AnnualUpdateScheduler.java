package com.homeAppliances.scheduler;


import com.homeAppliances.controller.HomeController;

import java.time.Clock;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
public class AnnualUpdateScheduler {

    private static final int UPDATE_HOUR = 1; // 1:00 AM

    private final HomeController controller;
    private final Clock clock;
    private final ZoneId zoneId;
    private final ScheduledExecutorService executor;

    public AnnualUpdateScheduler(HomeController controller) {
        this(controller, Clock.systemDefaultZone(), ZoneId.systemDefault());
    }

    public AnnualUpdateScheduler(HomeController controller, Clock clock, ZoneId zoneId) {
        this.controller = Objects.requireNonNull(controller, "controller");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.zoneId = Objects.requireNonNull(zoneId, "zoneId");
        this.executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "annual-update-scheduler");
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Arm the scheduler. The first run will fire at the next January 1st at
     * 1:00 AM local time; subsequent runs are scheduled automatically.
     */
    public void start() {
        scheduleNext();
    }

    public void stop() {
        executor.shutdownNow();
    }

    long calculateDelayUntilNextUpdate() {
        ZonedDateTime now = ZonedDateTime.now(clock.withZone(zoneId));
        ZonedDateTime nextRun = now
            .withMonth(1)
            .withDayOfMonth(1)
            .withHour(UPDATE_HOUR)
            .withMinute(0)
            .withSecond(0)
            .withNano(0);

        if (!nextRun.isAfter(now)) {
            nextRun = nextRun.plusYears(1);
        }

        return Duration.between(now, nextRun).toMillis();
    }

    private void scheduleNext() {
        long delayMs = calculateDelayUntilNextUpdate();
        try {
            executor.schedule(this::runUpdate, delayMs, TimeUnit.MILLISECONDS);
        } catch (RuntimeException ex) {
        }
    }

    void runUpdate() {
        try {
            controller.turnOffAll();
        } catch (RuntimeException ex) {
        } finally {
            if (!executor.isShutdown()) {
                scheduleNext();
            }
        }
    }
}
