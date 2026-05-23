package com.homeAppliances.appliance;

import java.util.Objects;

public class Light implements Appliance {

    /** Switch positions for the light. */
    public enum SwitchState { ON, OFF }

    private final String name;
    private SwitchState switchState;

    public Light(String name) {
        this.name = Objects.requireNonNull(name, "name");
        this.switchState = SwitchState.OFF;
    }

    @Override
    public void turnOn() {
        toggleSwitch(SwitchState.ON);
    }

    @Override
    public void turnOff() {
        toggleSwitch(SwitchState.OFF);
    }

    public void toggleSwitch(SwitchState newState) {
        this.switchState = Objects.requireNonNull(newState, "newState");
    }

    public SwitchState getSwitchState() {
        return switchState;
    }

    @Override
    public boolean isOn() {
        return switchState == SwitchState.ON;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "Light{name='" + name + "', switch=" + switchState + "}";
    }
}
