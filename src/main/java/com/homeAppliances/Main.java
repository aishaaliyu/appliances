package com.homeAppliances;


import com.homeAppliances.appliance.AirConditioner;
import com.homeAppliances.appliance.AirConditioner.ThermostatMode;
import com.homeAppliances.appliance.Appliance;
import com.homeAppliances.appliance.Fan;
import com.homeAppliances.appliance.Light;
import com.homeAppliances.controller.HomeController;
import com.homeAppliances.scheduler.AnnualUpdateScheduler;


public class Main {

    public static void main(String[] args) {
        Light livingRoomLight = new Light("Living Room Light");
        Fan bedroomFan = new Fan("Bedroom Fan");
        AirConditioner ac = new AirConditioner("Main AC");

        HomeController controller = new HomeController();
        controller.addAppliance(livingRoomLight);
        controller.addAppliance(bedroomFan);
        controller.addAppliance(ac);

        // Each appliance can be controlled via its own specific mechanism...
        livingRoomLight.toggleSwitch(Light.SwitchState.ON);
        bedroomFan.setSpeed(2);
        ac.setThermostatMode(ThermostatMode.COOL);

        System.out.println("--- After turning everything on ---");
        printState(controller);

        // Arm the annual scheduler.
        AnnualUpdateScheduler scheduler = new AnnualUpdateScheduler(controller);
        scheduler.start();

        // Simulate the annual update right now for the demo.
        System.out.println("\n--- Simulating annual system update ---");
        controller.turnOffAll();

        System.out.println("\n--- After update ---");
        printState(controller);

        scheduler.stop();
    }

    private static void printState(HomeController controller) {
        for (Appliance appliance : controller.getAppliances()) {
            System.out.printf("  %-22s on=%s  detail=%s%n",
                    appliance.getName(), appliance.isOn(), appliance);
        }
    }
}
