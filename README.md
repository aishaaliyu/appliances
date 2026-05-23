# Home Appliances

A small Java project that models a few common home appliances (a light, a fan, and an air conditioner) and a central controller that can manage them together. It also includes a simple scheduler that turns everything off once a year as part of a yearly "reset".

The project is mostly meant as a learning exercise in clean object-oriented design and unit testing.

## What's inside

```
homeAppliancces/
├── pom.xml                          Maven build file
├── README.md                        You are here
└── src/
    ├── main/java/com/homeAppliances/
    │   ├── Main.java                Demo entry point
    │   ├── appliance/
    │   │   ├── Appliance.java       Shared interface (turnOn, turnOff, isOn, getName)
    │   │   ├── Fan.java             Fan with speeds 0–2
    │   │   ├── Light.java           Light with ON / OFF switch
    │   │   └── AirConditioner.java  AC with thermostat modes (OFF, COOL, HEAT, FAN)
    │   ├── controller/
    │   │   └── HomeController.java  Keeps track of appliances and can turn them all off
    │   └── scheduler/
    │       └── AnnualUpdateScheduler.java  Runs turnOffAll() each year at Jan 1, 01:00
    └── test/java/com/homeAppliances/
        ├── appliance/               Unit tests for Fan, Light, AirConditioner
        ├── controller/              Unit tests for HomeController
        └── scheduler/               Unit tests for AnnualUpdateScheduler
```

The idea is straightforward: every appliance implements the same `Appliance` interface, the `HomeController` holds a list of them, and the `AnnualUpdateScheduler` uses the controller to switch everything off once a year.

## What you need

- Java 17 (or newer)
- Maven 3.6+

You can check that both are installed by running:

```
java -version
mvn -version
```

## Running the demo

From the project's root folder (the one with `pom.xml`):

```
mvn compile
mvn exec:java -Dexec.mainClass="com.homeAppliances.Main"
```

If you'd rather not use the `exec` plugin, you can run it directly with `java` after compiling:

```
mvn compile
java -cp target/classes com.homeAppliances.Main
```

You should see the state of each appliance printed before and after the simulated annual update.

## Running the tests

```
mvn test
```

This runs all the JUnit 5 tests under `src/test/java`. They cover the default state of each appliance, the state changes triggered by `turnOn` / `turnOff`, the controller's add/remove/turn-off-all behaviour, and the scheduler's delay calculation.

## Notes

The annual scheduler in `Main` is started and immediately stopped so the demo can exit cleanly. In a real deployment you'd start it once and leave it running in the background.

## AI tools used

Claude Code was used to help write the unit tests under `src/test/java` and to draft this README. The application code itself was written by hand; the AI's role was limited to scaffolding the test cases and producing the project documentation.
