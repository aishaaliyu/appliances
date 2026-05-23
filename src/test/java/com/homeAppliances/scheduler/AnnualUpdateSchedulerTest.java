package com.homeAppliances.scheduler;

import com.homeAppliances.appliance.Appliance;
import com.homeAppliances.appliance.Fan;
import com.homeAppliances.controller.HomeController;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for {@link AnnualUpdateScheduler}.
 *
 * <p>Covers:
 * <ul>
 *     <li>Null-rejection in the constructors.</li>
 *     <li>{@code calculateDelayUntilNextUpdate()} for instants before, at,
 *         and after the next scheduled Jan 1 01:00 firing.</li>
 *     <li>{@code runUpdate()} delegating to {@link HomeController#turnOffAll()}.</li>
 * </ul>
 */
class AnnualUpdateSchedulerTest {

    private static final ZoneId UTC = ZoneOffset.UTC;

    private static Clock fixedClockAt(int year, int month, int day, int hour, int minute) {
        ZonedDateTime instant = LocalDateTime.of(year, month, day, hour, minute).atZone(UTC);
        return Clock.fixed(instant.toInstant(), UTC);
    }

    @Nested
    @DisplayName("Default state when initialized")
    class DefaultState {

        @Test
        @DisplayName("Constructor rejects a null HomeController")
        void singleArgConstructorRejectsNullController() {
            assertThrows(NullPointerException.class,
                () -> new AnnualUpdateScheduler(null));
        }

        @Test
        @DisplayName("Full constructor rejects null arguments")
        void fullConstructorRejectsNulls() {
            HomeController controller = new HomeController();
            Clock clock = Clock.systemUTC();

            assertThrows(NullPointerException.class,
                () -> new AnnualUpdateScheduler(null, clock, UTC));
            assertThrows(NullPointerException.class,
                () -> new AnnualUpdateScheduler(controller, null, UTC));
            assertThrows(NullPointerException.class,
                () -> new AnnualUpdateScheduler(controller, clock, null));
        }
    }

    @Nested
    @DisplayName("calculateDelayUntilNextUpdate()")
    class DelayCalculation {

        @Test
        @DisplayName("Mid-year clock schedules next Jan 1 at 01:00 of the following year")
        void midYearSchedulesNextJanuaryFirst() {
            // 2026-06-15 12:00 UTC
            Clock clock = fixedClockAt(2026, 6, 15, 12, 0);
            AnnualUpdateScheduler scheduler =
                new AnnualUpdateScheduler(new HomeController(), clock, UTC);

            long delay = scheduler.calculateDelayUntilNextUpdate();

            long expected = Duration.between(
                LocalDateTime.of(2026, 6, 15, 12, 0).atZone(UTC),
                LocalDateTime.of(2027, 1, 1, 1, 0).atZone(UTC)
            ).toMillis();
            assertEquals(expected, delay);
        }

        @Test
        @DisplayName("Just before Jan 1 01:00 schedules for that same firing")
        void justBeforeFiringSchedulesForSameYear() {
            // 2026-01-01 00:30 UTC -> next fire is 2026-01-01 01:00 UTC
            Clock clock = fixedClockAt(2026, 1, 1, 0, 30);
            AnnualUpdateScheduler scheduler =
                new AnnualUpdateScheduler(new HomeController(), clock, UTC);

            long delay = scheduler.calculateDelayUntilNextUpdate();

            assertEquals(Duration.ofMinutes(30).toMillis(), delay);
        }

        @Test
        @DisplayName("At exactly Jan 1 01:00 schedules for the next year (not zero)")
        void atExactlyFiringSchedulesNextYear() {
            // 2026-01-01 01:00 UTC -> nextRun.isAfter(now) is false, so push to next year
            Clock clock = fixedClockAt(2026, 1, 1, 1, 0);
            AnnualUpdateScheduler scheduler =
                new AnnualUpdateScheduler(new HomeController(), clock, UTC);

            long delay = scheduler.calculateDelayUntilNextUpdate();

            long expected = Duration.between(
                LocalDateTime.of(2026, 1, 1, 1, 0).atZone(UTC),
                LocalDateTime.of(2027, 1, 1, 1, 0).atZone(UTC)
            ).toMillis();
            assertEquals(expected, delay);
        }

        @Test
        @DisplayName("Just after Jan 1 01:00 schedules for the next year")
        void justAfterFiringSchedulesNextYear() {
            // 2026-01-01 01:00:00.001 -> ~1 year minus 1ms until next run
            Clock clock = fixedClockAt(2026, 1, 1, 1, 1);
            AnnualUpdateScheduler scheduler =
                new AnnualUpdateScheduler(new HomeController(), clock, UTC);

            long delay = scheduler.calculateDelayUntilNextUpdate();

            long expected = Duration.between(
                LocalDateTime.of(2026, 1, 1, 1, 1).atZone(UTC),
                LocalDateTime.of(2027, 1, 1, 1, 0).atZone(UTC)
            ).toMillis();
            assertEquals(expected, delay);
        }
    }

    @Nested
    @DisplayName("runUpdate() behaviour")
    class RunUpdate {

        @Test
        @DisplayName("runUpdate turns off every appliance via the controller")
        void runUpdateTurnsOffAppliances() {
            HomeController controller = new HomeController();
            Fan fan = new Fan("Living Room Fan");
            fan.turnOn();
            controller.addAppliance(fan);

            AnnualUpdateScheduler scheduler = new AnnualUpdateScheduler(
                controller,
                fixedClockAt(2026, 6, 15, 12, 0),
                UTC);

            try {
                scheduler.runUpdate();

                assertFalse(fan.isOn(),
                    "runUpdate() should delegate to controller.turnOffAll()");
            } finally {
                scheduler.stop();
            }
        }

        @Test
        @DisplayName("runUpdate swallows exceptions thrown by appliances")
        void runUpdateSwallowsExceptions() {
            HomeController controller = new HomeController();
            CountingAppliance bad = new CountingAppliance();
            controller.addAppliance(bad);

            AnnualUpdateScheduler scheduler = new AnnualUpdateScheduler(
                controller,
                fixedClockAt(2026, 6, 15, 12, 0),
                UTC);

            try {
                scheduler.runUpdate();

                assertEquals(1, bad.turnOffCount.get(),
                    "turnOff should have been invoked exactly once");
            } finally {
                scheduler.stop();
            }
        }
    }

    /**
     * Test-only Appliance that records turnOff() calls and throws.
     */
    private static final class CountingAppliance implements Appliance {
        final AtomicInteger turnOffCount = new AtomicInteger();

        @Override
        public void turnOn() {
            // no-op
        }

        @Override
        public void turnOff() {
            turnOffCount.incrementAndGet();
            throw new RuntimeException("boom");
        }

        @Override
        public boolean isOn() {
            return false;
        }

        @Override
        public String getName() {
            return "Counting";
        }
    }
}
