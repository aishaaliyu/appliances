package com.homeAppliances.appliance;

import java.util.Objects;


public class AirConditioner implements Appliance {

    /** Supported thermostat modes. */
    public enum ThermostatMode { OFF, COOL, HEAT, FAN }

    private static final ThermostatMode DEFAULT_ON_MODE = ThermostatMode.COOL;

    private final String name;
    private ThermostatMode thermostatMode;

    public AirConditioner(String name) {
        this.name = Objects.requireNonNull(name, "name");
        this.thermostatMode = ThermostatMode.OFF;
    }

    @Override
    public void turnOn() {
        setThermostatMode(DEFAULT_ON_MODE);
    }

    @Override
    public void turnOff() {
        setThermostatMode(ThermostatMode.OFF);
    }

    public void setThermostatMode(ThermostatMode mode) {
        this.thermostatMode = Objects.requireNonNull(mode, "mode");
    }

    public ThermostatMode getThermostatMode() {
        return thermostatMode;
    }

    @Override
    public boolean isOn() {
        return thermostatMode != ThermostatMode.OFF;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "AirConditioner{name='" + name + "', mode=" + thermostatMode + "}";
    }
}
