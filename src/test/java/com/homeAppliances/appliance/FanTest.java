package com.homeAppliances.appliance;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link Fan}.
 *
 * <p>The tests are organized around two themes requested for coverage:
 * <ul>
 *     <li>The default state of a newly constructed Fan.</li>
 *     <li>State changes triggered by {@code turnOn}, {@code turnOff},
 *         and {@code setSpeed} (including invalid speed handling).</li>
 * </ul>
 */
class FanTest {

    @Nested
    @DisplayName("Default state when initialized")
    class DefaultState {

        @Test
        @DisplayName("New fan is off (speed == OFF_SPEED)")
        void newFanHasOffSpeed() {
            Fan fan = new Fan("Living Room Fan");

            assertEquals(Fan.OFF_SPEED, fan.getSpeed(),
                "A newly constructed Fan should start at OFF_SPEED");
        }

        @Test
        @DisplayName("New fan reports isOn() == false")
        void newFanIsNotOn() {
            Fan fan = new Fan("Bedroom Fan");

            assertFalse(fan.isOn(),
                "A newly constructed Fan should not be considered on");
        }

        @Test
        @DisplayName("New fan stores the provided name")
        void newFanReturnsItsName() {
            Fan fan = new Fan("Kitchen Fan");

            assertEquals("Kitchen Fan", fan.getName());
        }

        @Test
        @DisplayName("Constructor rejects null name with NullPointerException")
        void constructorRejectsNullName() {
            assertThrows(NullPointerException.class, () -> new Fan(null));
        }
    }

    @Nested
    @DisplayName("Change of state")
    class StateChanges {

        @Test
        @DisplayName("turnOn() moves the fan to MIN_ACTIVE_SPEED and marks it on")
        void turnOnSetsMinActiveSpeed() {
            Fan fan = new Fan("Office Fan");

            fan.turnOn();

            assertEquals(Fan.MIN_ACTIVE_SPEED, fan.getSpeed(),
                "turnOn() should set the speed to MIN_ACTIVE_SPEED");
            assertTrue(fan.isOn(),
                "Fan should report isOn() == true after turnOn()");
        }

        @Test
        @DisplayName("turnOff() resets the fan to OFF_SPEED and marks it off")
        void turnOffResetsSpeed() {
            Fan fan = new Fan("Patio Fan");
            fan.setSpeed(Fan.MAX_SPEED);

            fan.turnOff();

            assertEquals(Fan.OFF_SPEED, fan.getSpeed(),
                "turnOff() should set the speed back to OFF_SPEED");
            assertFalse(fan.isOn(),
                "Fan should report isOn() == false after turnOff()");
        }

        @Test
        @DisplayName("setSpeed() accepts MAX_SPEED and updates state")
        void setSpeedAcceptsMaxSpeed() {
            Fan fan = new Fan("Garage Fan");

            fan.setSpeed(Fan.MAX_SPEED);

            assertEquals(Fan.MAX_SPEED, fan.getSpeed());
            assertTrue(fan.isOn(),
                "Fan running at MAX_SPEED should be considered on");
        }

        @Test
        @DisplayName("setSpeed() accepts OFF_SPEED and turns the fan off")
        void setSpeedAcceptsOffSpeed() {
            Fan fan = new Fan("Hallway Fan");
            fan.turnOn();

            fan.setSpeed(Fan.OFF_SPEED);

            assertEquals(Fan.OFF_SPEED, fan.getSpeed());
            assertFalse(fan.isOn());
        }

        @Test
        @DisplayName("setSpeed() rejects values below OFF_SPEED")
        void setSpeedRejectsNegativeValues() {
            Fan fan = new Fan("Attic Fan");

            assertThrows(IllegalArgumentException.class,
                () -> fan.setSpeed(-1));
        }

        @Test
        @DisplayName("setSpeed() rejects values above MAX_SPEED")
        void setSpeedRejectsValuesAboveMax() {
            Fan fan = new Fan("Basement Fan");

            assertThrows(IllegalArgumentException.class,
                () -> fan.setSpeed(Fan.MAX_SPEED + 1));
        }

        @Test
        @DisplayName("Invalid setSpeed() does not mutate existing speed")
        void invalidSetSpeedLeavesStateUnchanged() {
            Fan fan = new Fan("Study Fan");
            fan.setSpeed(Fan.MIN_ACTIVE_SPEED);

            assertThrows(IllegalArgumentException.class,
                () -> fan.setSpeed(99));

            assertEquals(Fan.MIN_ACTIVE_SPEED, fan.getSpeed(),
                "Speed should remain at its previous valid value after a rejected change");
        }

        @Test
        @DisplayName("toString() reflects current name and speed")
        void toStringReflectsState() {
            Fan fan = new Fan("Ceiling Fan");
            fan.setSpeed(Fan.MAX_SPEED);

            assertEquals(
                "Fan{name='Ceiling Fan', speed=" + Fan.MAX_SPEED + "}",
                fan.toString());
        }
    }
}
