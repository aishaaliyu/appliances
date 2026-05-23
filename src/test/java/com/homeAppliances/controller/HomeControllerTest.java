package com.homeAppliances.controller;

import com.homeAppliances.appliance.AirConditioner;
import com.homeAppliances.appliance.Appliance;
import com.homeAppliances.appliance.Fan;
import com.homeAppliances.appliance.Light;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link HomeController}.
 *
 * <p>Covers:
 * <ul>
 *     <li>The default (empty) state of a newly constructed controller.</li>
 *     <li>Adding and removing appliances, including null handling.</li>
 *     <li>{@link HomeController#getAppliances()} returning an unmodifiable view.</li>
 *     <li>{@link HomeController#turnOffAll()} turning off every registered appliance
 *         and tolerating exceptions from individual appliances.</li>
 * </ul>
 */
class HomeControllerTest {

    @Nested
    @DisplayName("Default state when initialized")
    class DefaultState {

        @Test
        @DisplayName("New controller has no appliances")
        void newControllerHasNoAppliances() {
            HomeController controller = new HomeController();

            assertTrue(controller.getAppliances().isEmpty(),
                "Newly constructed HomeController should have no appliances");
        }
    }

    @Nested
    @DisplayName("Managing appliances")
    class ManagingAppliances {

        @Test
        @DisplayName("addAppliance registers the appliance")
        void addApplianceRegistersIt() {
            HomeController controller = new HomeController();
            Fan fan = new Fan("Ceiling Fan");

            controller.addAppliance(fan);

            List<Appliance> snapshot = controller.getAppliances();
            assertEquals(1, snapshot.size());
            assertSame(fan, snapshot.get(0));
        }

        @Test
        @DisplayName("addAppliance(null) throws NullPointerException")
        void addApplianceRejectsNull() {
            HomeController controller = new HomeController();

            assertThrows(NullPointerException.class,
                () -> controller.addAppliance(null));
        }

        @Test
        @DisplayName("removeAppliance removes a registered appliance")
        void removeApplianceRemovesIt() {
            HomeController controller = new HomeController();
            Light light = new Light("Hallway Light");
            controller.addAppliance(light);

            controller.removeAppliance(light);

            assertTrue(controller.getAppliances().isEmpty());
        }

        @Test
        @DisplayName("removeAppliance for an unknown appliance is a no-op")
        void removeApplianceForUnknownIsNoOp() {
            HomeController controller = new HomeController();
            Fan fan = new Fan("Bedroom Fan");
            controller.addAppliance(fan);

            controller.removeAppliance(new Light("Other"));

            assertEquals(1, controller.getAppliances().size());
            assertSame(fan, controller.getAppliances().get(0));
        }

        @Test
        @DisplayName("getAppliances returns an unmodifiable view")
        void getAppliancesIsUnmodifiable() {
            HomeController controller = new HomeController();
            controller.addAppliance(new Fan("Patio Fan"));

            List<Appliance> snapshot = controller.getAppliances();

            assertThrows(UnsupportedOperationException.class,
                () -> snapshot.add(new Light("X")));
        }
    }

    @Nested
    @DisplayName("turnOffAll behaviour")
    class TurnOffAll {

        @Test
        @DisplayName("turnOffAll turns every registered appliance off")
        void turnOffAllTurnsEveryApplianceOff() {
            HomeController controller = new HomeController();
            Fan fan = new Fan("Office Fan");
            Light light = new Light("Office Light");
            AirConditioner ac = new AirConditioner("Office AC");
            fan.turnOn();
            light.turnOn();
            ac.turnOn();
            controller.addAppliance(fan);
            controller.addAppliance(light);
            controller.addAppliance(ac);

            controller.turnOffAll();

            assertFalse(fan.isOn());
            assertFalse(light.isOn());
            assertFalse(ac.isOn());
        }

        @Test
        @DisplayName("turnOffAll on empty controller does not throw")
        void turnOffAllOnEmptyDoesNotThrow() {
            HomeController controller = new HomeController();

            controller.turnOffAll(); // should be a no-op
        }

        @Test
        @DisplayName("turnOffAll continues when one appliance throws")
        void turnOffAllSwallowsExceptions() {
            HomeController controller = new HomeController();
            ThrowingAppliance bad = new ThrowingAppliance("Faulty");
            Fan good = new Fan("Healthy Fan");
            good.turnOn();
            controller.addAppliance(bad);
            controller.addAppliance(good);

            controller.turnOffAll();

            assertTrue(bad.turnOffAttempted,
                "turnOff should have been attempted on the throwing appliance");
            assertFalse(good.isOn(),
                "Subsequent appliance should still be turned off");
        }
    }

    /**
     * Minimal in-test Appliance whose turnOff() always throws, used to verify
     * HomeController.turnOffAll() tolerates failures from individual appliances.
     */
    private static final class ThrowingAppliance implements Appliance {
        private final String name;
        boolean turnOffAttempted;

        ThrowingAppliance(String name) {
            this.name = name;
        }

        @Override
        public void turnOn() {
            // no-op
        }

        @Override
        public void turnOff() {
            turnOffAttempted = true;
            throw new RuntimeException("boom");
        }

        @Override
        public boolean isOn() {
            return false;
        }

        @Override
        public String getName() {
            return name;
        }
    }
}
