package com.homeAppliances.appliance;

import com.homeAppliances.appliance.AirConditioner.ThermostatMode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link AirConditioner}.
 *
 * <p>Covers:
 * <ul>
 *     <li>The default state of a newly constructed AirConditioner.</li>
 *     <li>State changes triggered by {@code turnOn}, {@code turnOff},
 *         and {@code setThermostatMode} across every {@link ThermostatMode}
 *         value (including null handling).</li>
 * </ul>
 */
class AirConditionerTest {

    @Nested
    @DisplayName("Default state when initialized")
    class DefaultState {

        @Test
        @DisplayName("New AC starts in thermostat mode OFF")
        void newAcStartsOff() {
            AirConditioner ac = new AirConditioner("Living Room AC");

            assertEquals(ThermostatMode.OFF, ac.getThermostatMode(),
                "A newly constructed AirConditioner should start in OFF mode");
        }

        @Test
        @DisplayName("New AC reports isOn() == false")
        void newAcIsNotOn() {
            AirConditioner ac = new AirConditioner("Bedroom AC");

            assertFalse(ac.isOn(),
                "A newly constructed AirConditioner should not be considered on");
        }

        @Test
        @DisplayName("New AC stores the provided name")
        void newAcReturnsItsName() {
            AirConditioner ac = new AirConditioner("Kitchen AC");

            assertEquals("Kitchen AC", ac.getName());
        }

        @Test
        @DisplayName("Constructor rejects null name with NullPointerException")
        void constructorRejectsNullName() {
            assertThrows(NullPointerException.class,
                () -> new AirConditioner(null));
        }
    }

    @Nested
    @DisplayName("Change of state")
    class StateChanges {

        @Test
        @DisplayName("turnOn() moves the AC to COOL (default on mode) and marks it on")
        void turnOnSetsDefaultMode() {
            AirConditioner ac = new AirConditioner("Office AC");

            ac.turnOn();

            assertEquals(ThermostatMode.COOL, ac.getThermostatMode(),
                "turnOn() should switch to the default on mode (COOL)");
            assertTrue(ac.isOn(),
                "AC should report isOn() == true after turnOn()");
        }

        @Test
        @DisplayName("turnOff() resets the AC to OFF and marks it off")
        void turnOffResetsMode() {
            AirConditioner ac = new AirConditioner("Patio AC");
            ac.setThermostatMode(ThermostatMode.HEAT);

            ac.turnOff();

            assertEquals(ThermostatMode.OFF, ac.getThermostatMode());
            assertFalse(ac.isOn(),
                "AC should report isOn() == false after turnOff()");
        }

        @Test
        @DisplayName("setThermostatMode(HEAT) updates state and reports on")
        void setThermostatModeHeat() {
            AirConditioner ac = new AirConditioner("Garage AC");

            ac.setThermostatMode(ThermostatMode.HEAT);

            assertEquals(ThermostatMode.HEAT, ac.getThermostatMode());
            assertTrue(ac.isOn(),
                "AC in HEAT mode should be considered on");
        }

        @Test
        @DisplayName("setThermostatMode(FAN) updates state and reports on")
        void setThermostatModeFan() {
            AirConditioner ac = new AirConditioner("Hallway AC");

            ac.setThermostatMode(ThermostatMode.FAN);

            assertEquals(ThermostatMode.FAN, ac.getThermostatMode());
            assertTrue(ac.isOn(),
                "AC in FAN mode should be considered on");
        }

        @Test
        @DisplayName("setThermostatMode(OFF) turns the AC off")
        void setThermostatModeOff() {
            AirConditioner ac = new AirConditioner("Attic AC");
            ac.turnOn();

            ac.setThermostatMode(ThermostatMode.OFF);

            assertEquals(ThermostatMode.OFF, ac.getThermostatMode());
            assertFalse(ac.isOn());
        }

        @Test
        @DisplayName("setThermostatMode(null) throws NullPointerException")
        void setThermostatModeRejectsNull() {
            AirConditioner ac = new AirConditioner("Basement AC");

            assertThrows(NullPointerException.class,
                () -> ac.setThermostatMode(null));
        }

        @Test
        @DisplayName("Transitions between modes update state correctly")
        void modeTransitionsAreApplied() {
            AirConditioner ac = new AirConditioner("Study AC");

            ac.setThermostatMode(ThermostatMode.COOL);
            assertEquals(ThermostatMode.COOL, ac.getThermostatMode());
            assertTrue(ac.isOn());

            ac.setThermostatMode(ThermostatMode.HEAT);
            assertEquals(ThermostatMode.HEAT, ac.getThermostatMode());
            assertTrue(ac.isOn());

            ac.setThermostatMode(ThermostatMode.FAN);
            assertEquals(ThermostatMode.FAN, ac.getThermostatMode());
            assertTrue(ac.isOn());

            ac.turnOff();
            assertEquals(ThermostatMode.OFF, ac.getThermostatMode());
            assertFalse(ac.isOn());
        }

        @Test
        @DisplayName("toString() reflects current name and thermostat mode")
        void toStringReflectsState() {
            AirConditioner ac = new AirConditioner("Ceiling AC");
            ac.setThermostatMode(ThermostatMode.HEAT);

            assertEquals(
                "AirConditioner{name='Ceiling AC', mode=HEAT}",
                ac.toString());
        }
    }
}
