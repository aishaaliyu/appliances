package com.homeAppliances.appliance;


public interface Appliance {

    /**
     * Turn the appliance on using its appliance-specific default
     */
    void turnOn();

    /**
     * Turn the appliance off using its appliance-specific mechanism
     */
    void turnOff();

    /**
     * @return true if the appliance is currently in an active/on state.
     */
    boolean isOn();

    /**
     * Identifier for the appliance instance.
     */
    String getName();
}
