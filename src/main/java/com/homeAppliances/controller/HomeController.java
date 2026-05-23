package com.homeAppliances.controller;

import com.homeAppliances.appliance.Appliance;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
//import java.util.logging.Level;
//import java.util.logging.Logger;


public class HomeController {

//    private static final Logger LOGGER = Logger.getLogger(HomeController.class.getName());

    private final List<Appliance> appliances = new CopyOnWriteArrayList<>();

    public void addAppliance(Appliance appliance) {
        Objects.requireNonNull(appliance, "appliance");
        appliances.add(appliance);
    }

    public void removeAppliance(Appliance appliance) {
        appliances.remove(appliance);
    }

    /**
     * @return an unmodifiable snapshot view of the registered appliances.
     */
    public List<Appliance> getAppliances() {
        return Collections.unmodifiableList(appliances);
    }


    public void turnOffAll() {
//        LOGGER.info(() -> "Turning off " + appliances.size() + " appliance(s)");
        for (Appliance appliance : appliances) {
            try {
                appliance.turnOff();
//                LOGGER.fine(() -> "Turned off: " + appliance.getName());
            } catch (RuntimeException ex) {
//                LOGGER.log(Level.WARNING,
//                    ex,
//                    () -> "Failed to turn off appliance: " + appliance.getName());
            }
        }
    }
}
