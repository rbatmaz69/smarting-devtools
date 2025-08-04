package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import de.hhn.it.devtools.components.plantcare.*;
import javafx.application.Application;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point for the Smart Plant Care UI.
 */
public class PlantCareApp extends Application {

  private static final Logger log = LoggerFactory.getLogger(PlantCareApp.class);

  @Override
  public void start(Stage primaryStage) {
    DemoControlFacade demoControl = new DemoPlantCareUsageImpl();
    ScenarioController scenarioController = new ScenarioController();
    PlantCareService plantCareService = new PlantCareServiceImpl(scenarioController);
    plantCareService.registerPlantWarningListener(new ConditionWarningPopupHelper());

    // Zwei Demo-Pflanzen anlegen
    PlantCareInstruction tulipCare = new PlantCareInstruction(0.5, 3);
    PlantCareInstruction cactusCare = new PlantCareInstruction(0.1, 14);
    PlantSpecies tulip = new PlantSpecies("Tulip", tulipCare, 15.0, 25.0, 60.0);
    PlantSpecies cactus = new PlantSpecies("Cactus", cactusCare, 20.0, 35.0, 30.0);

    Plant tulip1 = new Plant("Tulip 1", tulip, "Window");
    Plant cactus1 = new Plant("Cactus 1", cactus, "Shelf");

    MoistureSensor tuilipMoistureSensor = new MoistureSensor();
    MoistureSensor cactusMoistureSensor = new MoistureSensor();

    plantCareService.registerPlant(tulip1, tuilipMoistureSensor, new TemperatureSensor());
    plantCareService.registerPlant(cactus1, cactusMoistureSensor, new TemperatureSensor());

    tulip1.setMoistureLevel(60.0);
    cactus1.setMoistureLevel(30.0);

    tuilipMoistureSensor.setCurrentMoisture(60.0);
    cactusMoistureSensor.setCurrentMoisture(30.0);

    tulip1.setImagePath("plantcare/tulip.png");
    cactus1.setImagePath("plantcare/cactus.png");

    tulip1.setCustomInstructions("No Special Instructions.");
    cactus1.setCustomInstructions("Don't take the Cactus outside! It's very sensitive to water.");

    new MainView(primaryStage, demoControl, plantCareService);
    log.info("PlantCare Application started successfully.");
  }

  public static void main(String[] args) {
    launch();
  }
}