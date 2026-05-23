package com.homeAppliances.appliance;

import java.util.Objects;

public class Fan implements Appliance {

    /** Speed positions for the Fan. */

    public static final int OFF_SPEED = 0;
    public static final int MIN_ACTIVE_SPEED = 1;
    public static final int MAX_SPEED = 2;

    private final String name;
    private int speed;

    public Fan(String name) {
        this.name = Objects.requireNonNull(name, "name");
        this.speed = OFF_SPEED;
    }

    @Override
    public void turnOn() {
        setSpeed(MIN_ACTIVE_SPEED);
    }

    @Override
    public void turnOff() {
        setSpeed(OFF_SPEED);
    }

    public void setSpeed(int newSpeed) {
        if (newSpeed < OFF_SPEED || newSpeed > MAX_SPEED) {
            throw new IllegalArgumentException(
                "Fan speed must be between " + OFF_SPEED + " and " + MAX_SPEED
                    + " (inclusive), got: " + newSpeed);
        }
        this.speed = newSpeed;
    }

    public int getSpeed() {
        return speed;
    }

    @Override
    public boolean isOn() {
        return speed > OFF_SPEED;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "Fan{name='" + name + "', speed=" + speed + "}";
    }
}
