package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.CareWarningType;
import de.hhn.it.devtools.apis.plantcare.DemoControlFacade;
import de.hhn.it.devtools.apis.plantcare.IdealCondition;
import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareInstruction;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import de.hhn.it.devtools.apis.plantcare.PlantCondition;
import de.hhn.it.devtools.apis.plantcare.PlantSpecies;
import de.hhn.it.devtools.apis.plantcare.Weather;
import java.util.List;

/**
 * Demo application for simulating and displaying plant conditions
 * using the integrated environment and plant care services.
 */
public class DemoPlantCareUsage {

  /**
   * Demo application for simulating and displaying plant conditions
   * using the integrated environment and plant care services.
   */
  public static void main(String[] args) {
    // --- SETUP ---
    // 1. Create the environment controller. This manages the global state.
    DemoControlFacade demoControl = new DemoPlantCareUsageImpl();

    // 2. Create the plant care service and inject the environment controller.
    // This links the plants to the global environment.
    PlantCareService plantCareService = new PlantCareServiceImpl((ScenarioController) demoControl);

    // 3. Create a PlantConditionEvaluator instance (not used in the main scenarios but available).
    PlantConditionEvaluator evaluator = new PlantConditionEvaluator();

    // 4. Define plant species and care instructions
    PlantCareInstruction tulipCare = new PlantCareInstruction(0.5, 3);
    PlantCareInstruction cactusCare = new PlantCareInstruction(0.1, 14);
    PlantSpecies tulip = new PlantSpecies("Tulpe", tulipCare, 15.0, 25.0, 60.0);
    PlantSpecies cactus = new PlantSpecies("Kaktus", cactusCare, 20.0, 35.0, 30.0);

    // 5. Create plant instances
    Plant tulip1 = new Plant("Tulpe 1", tulip, "Fensterbank");
    Plant cactus1 = new Plant("Kaktus 1", cactus, "Regal");

    // 6. Register plants with the service (they get their own sensors)
    plantCareService.registerPlant(tulip1, new MoistureSensor(), new TemperatureSensor());
    plantCareService.registerPlant(cactus1, new MoistureSensor(), new TemperatureSensor());

    final List<Plant> allPlants = List.of(tulip1, cactus1);

    // --- START ---
    System.out.println("--- STARTZUSTAND ---");
    printEnvironmentStatus(demoControl);
    // Sync plant sensors with the initial environment state
    plantCareService.simulate();
    printAllPlantStatus(allPlants, plantCareService);


    // --- SCENARIO 1: A VERY SUNNY DAY ---
    System.out.println("\n\n--- SZENARIO 1: Ein sonniger Tag ---");
    demoControl.setWeather(Weather.SUN);
    System.out.println("--> Wetter auf SONNE gesetzt. Simuliere 5 Stunden.");
    demoControl.skipHours(5);
    printEnvironmentStatus(demoControl);
    // Sync plant sensors with the new environment state
    plantCareService.simulate();
    printAllPlantStatus(allPlants, plantCareService);


    // --- SCENARIO 2: WATERING ---
    System.out.println("\n\n--- SZENARIO 2: Die Pflanzen werden gegossen ---");
    demoControl.water();
    printEnvironmentStatus(demoControl);
    // Sync plant sensors with the new environment state
    plantCareService.simulate();
    printAllPlantStatus(allPlants, plantCareService);


    // --- SCENARIO 3: COLD SNAP ---
    System.out.println("\n\n--- SZENARIO 3: Ein Kälteeinbruch mit Schnee ---");
    demoControl.setWeather(Weather.SNOW);
    System.out.println("--> Wetter auf SCHNEE gesetzt. Simuliere 8 Stunden.");
    demoControl.skipHours(8);
    printEnvironmentStatus(demoControl);
    // Sync plant sensors with the new environment state
    plantCareService.simulate();
    printAllPlantStatus(allPlants, plantCareService);


    // --- SCENARIO 4: RESET ---
    System.out.println("\n\n--- SZENARIO 4: Simulation zurücksetzen ---");
    demoControl.reset();
    printEnvironmentStatus(demoControl);
    // Sync plant sensors with the reset environment state
    plantCareService.simulate();
    printAllPlantStatus(allPlants, plantCareService);
  }

  /**
   * Helper method to print the global environment status.
   *
   * @param control The DemoControlFacade instance to query for data.
   */
  public static void printEnvironmentStatus(DemoControlFacade control) {
    System.out.printf(">>> Umgebungs-Status (Stunde %02d | Wetter: %s)"
            + ": Temp: %.1f°C | Feucht.: %.1f%%%n",
        control.getCurrentHour(),
        control.getCurrentWeather(),
        control.getCurrentTemperature(),
        control.getCurrentMoisture());
  }

  /**
   * Helper method to print the status of all individual plants.
   *
   * @param plants The list of plants to check.
   * @param service The service to get their conditions from.
   */
  public static void printAllPlantStatus(List<Plant> plants, PlantCareService service) {
    for (Plant plant : plants) {
      System.out.println("\n  ==== " + plant.getName()
          + " am Standort " + plant.getLocation() + " ====");
      PlantCondition current = service.getCurrentCondition(plant);

      PlantSpecies species = plant.getSpecies();
      IdealCondition ideal = new IdealCondition(
          species.getMaxIdealTemperature(),
          species.getMinIdealTemperature(),
          species.getIdealMoisture()
      );

      System.out.println("  Aktueller Zustand: " + current);
      System.out.println("  Ist gesund? " + (service.isHealthy(current, ideal) ? "Ja" : "Nein"));

      List<CareWarningType> warnings = service.getWarnings(current, ideal);
      if (!warnings.isEmpty()) {
        System.out.println("  Warnungen:");
        warnings.forEach(w -> System.out.println("    - " + w.getWarningMessage()));
      }
    }
    System.out.println("======================================================");
  }
}
