package de.hhn.it.devtools.javafx.controllers;

import de.hhn.it.devtools.javafx.plantcare.ConditionWarningPopupHelper;
import javafx.scene.Parent;
import de.hhn.it.devtools.apis.plantcare.*;
import de.hhn.it.devtools.components.plantcare.*;
import de.hhn.it.devtools.javafx.plantcare.MainView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * Controller responsible for setting up and initializing the PlantCare demo application.
 * Registers plants, sensors, and listeners, and prepares the main UI view.
 */
public class PlantCareController extends Controller {
  private static final Logger log = LoggerFactory.getLogger(PlantCareController.class);
  private final Parent view;

  /**
   * Initializes the demo plants, species, care instructions, sensors, listeners,
   * and sets up the main view.
   */
  public PlantCareController() {
    DemoControlFacade demo = new DemoPlantCareUsageImpl();
    ScenarioController scenario = new ScenarioController();
    PlantCareService plantCareService = new PlantCareServiceImpl(scenario);
    plantCareService.registerPlantWarningListener(new ConditionWarningPopupHelper());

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


    tulip1.setImagePath("/plantcare/tulip.png");
    cactus1.setImagePath("/plantcare/cactus.png");

    tulip1.setCustomInstructions("No Special Instructions.");
    cactus1.setCustomInstructions("Don't take the Cactus outside! It's very sensitive to water.");

    MainView mv = new MainView(demo, plantCareService);
    this.view = mv.getView();
    log.info("PlantCare Application started successfully.");
  }

  /**
   * Returns the root view to be displayed by the host application.
   */
  public Parent getView() {
    return view;
  }

}