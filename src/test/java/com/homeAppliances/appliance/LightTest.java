package com.homeAppliances.appliance;

import com.homeAppliances.appliance.Light.SwitchState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link Light}.
 *
 * <p>Covers:
 * <ul>
 *     <li>The default state of a newly constructed Light.</li>
 *     <li>State changes triggered by {@code turnOn}, {@code turnOff},
 *         and direct {@code toggleSwitch} calls (including null handling).</li>
 * </ul>
 */
class LightTest {

    @Nested
    @DisplayName("Default state when initialized")
    class DefaultState {

        @Test
        @DisplayName("New light has switch state OFF")
        void newLightStartsOff() {
            Light light = new Light("Living Room Light");

            assertEquals(SwitchState.OFF, light.getSwitchState(),
                "A newly constructed Light should start in the OFF position");
        }

        @Test
        @DisplayName("New light reports isOn() == false")
        void newLightIsNotOn() {
            Light light = new Light("Bedroom Light");

            assertFalse(light.isOn(),
                "A newly constructed Light should not be considered on");
        }

        @Test
        @DisplayName("New light stores the provided name")
        void newLightReturnsItsName() {
            Light light = new Light("Kitchen Light");

            assertEquals("Kitchen Light", light.getName());
        }

        @Test
        @DisplayName("Constructor rejects null name with NullPointerException")
        void constructorRejectsNullName() {
            assertThrows(NullPointerException.class, () -> new Light(null));
        }
    }

    @Nested
    @DisplayName("Change of state")
    class StateChanges {

        @Test
        @DisplayName("turnOn() flips switch to ON and marks light on")
        void turnOnSetsSwitchToOn() {
            Light light = new Light("Office Light");

            light.turnOn();

            assertEquals(SwitchState.ON, light.getSwitchState());
            assertTrue(light.isOn(),
                "Light should report isOn() == true after turnOn()");
        }

        @Test
        @DisplayName("turnOff() flips switch to OFF and marks light off")
        void turnOffSetsSwitchToOff() {
            Light light = new Light("Patio Light");
            light.turnOn();

            light.turnOff();

            assertEquals(SwitchState.OFF, light.getSwitchState());
            assertFalse(light.isOn(),
                "Light should report isOn() == false after turnOff()");
        }

        @Test
        @DisplayName("toggleSwitch(ON) directly switches the light on")
        void toggleSwitchAcceptsOn() {
            Light light = new Light("Garage Light");

            light.toggleSwitch(SwitchState.ON);

            assertEquals(SwitchState.ON, light.getSwitchState());
            assertTrue(light.isOn());
        }

        @Test
        @DisplayName("toggleSwitch(OFF) directly switches the light off")
        void toggleSwitchAcceptsOff() {
            Light light = new Light("Hallway Light");
            light.turnOn();

            light.toggleSwitch(SwitchState.OFF);

            assertEquals(SwitchState.OFF, light.getSwitchState());
            assertFalse(light.isOn());
        }

        @Test
        @DisplayName("toggleSwitch(null) throws NullPointerException")
        void toggleSwitchRejectsNull() {
            Light light = new Light("Attic Light");

            assertThrows(NullPointerException.class,
                () -> light.toggleSwitch(null));
        }

        @Test
        @DisplayName("Repeated turnOn() calls leave the light on (idempotent)")
        void turnOnIsIdempotent() {
            Light light = new Light("Study Light");

            light.turnOn();
            light.turnOn();

            assertTrue(light.isOn());
            assertEquals(SwitchState.ON, light.getSwitchState());
        }

        @Test
        @DisplayName("toString() reflects current name and switch state")
        void toStringReflectsState() {
            Light light = new Light("Ceiling Light");
            light.turnOn();

            assertEquals(
                "Light{name='Ceiling Light', switch=ON}",
                light.toString());
        }
    }
}
