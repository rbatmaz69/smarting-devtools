package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.CareWarningType;
import de.hhn.it.devtools.apis.plantcare.DemoControlFacade;
import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareInstruction;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import de.hhn.it.devtools.apis.plantcare.PlantSpecies;
import de.hhn.it.devtools.apis.plantcare.Weather;
import de.hhn.it.devtools.components.plantcare.MoistureSensor;
import de.hhn.it.devtools.components.plantcare.TemperatureSensor;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * ControlInterface is the GUI panel that allows users to interact with the plant care system.
 * It provides controls for selecting a plant, setting environmental parameters (day, time, weather),
 * and triggering actions such as watering the selected plant or resetting the simulation.
 * This class implements the PlantWarningListener interface to receive warnings
 * directly from the PlantCareService, decoupling UI updates from the simulation logic.
 * The simulation logic runs asynchronously to prevent blocking the UI thread.
 */
public class ControlInterface {

  private static final Logger log = LoggerFactory.getLogger(ControlInterface.class);

  private final VBox root;
  private final DemoControlFacade demoControlFacade;
  private final PlantCareService plantCareService;
  private final MainView mainView;

  private final Slider daySlider;
  private final Slider timeOfDaySlider;
  private final Slider weatherSlider;

  private final ComboBox<Plant> plantSelector;
  private final VBox warningBox = new VBox(5);


  /**
   * Constructs a ControlInterface instance.
   *
   * @param demoControlFacade the facade to control demo environment variables like day and weather
   * @param plantCareService  the service managing plant data and actions
   * @param mainView          the main view to update after interactions
   */
  public ControlInterface(DemoControlFacade demoControlFacade, PlantCareService plantCareService,
                          MainView mainView) {
    this.demoControlFacade = demoControlFacade;
    this.plantCareService = plantCareService;
    this.mainView = mainView;

    root = new VBox(15);
    root.setPadding(new Insets(20));
    root.setPrefWidth(300);

    Label title = new Label("Control Panel");
    title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold;");

    root.getChildren().add(title);

    daySlider = new Slider(0, 6, 0);
    daySlider.setMajorTickUnit(1);
    daySlider.setMinorTickCount(0);
    daySlider.setSnapToTicks(true);
    daySlider.setShowTickMarks(true);
    daySlider.setShowTickLabels(true);
    Label[] dayLabelsArr = {
        new Label("Monday"), new Label("Tuesday"), new Label("Wednesday"),
        new Label("Thursday"), new Label("Friday"), new Label("Saturday"), new Label("Sunday")
    };
    javafx.scene.layout.HBox dayLabels = new javafx.scene.layout.HBox(10, dayLabelsArr);
    VBox dayBox = new VBox(5, new Label("Weekday:"), daySlider, dayLabels);
    daySlider.valueProperty().addListener((obs, oldVal, newVal) -> {
      String[] days =
          {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
      demoControlFacade.setDay(days[newVal.intValue()]);
      plantCareService.update();
      mainView.refreshCurrentScreen();
      log.debug("User changed day to {}", newVal.intValue());
    });

    timeOfDaySlider = new Slider(0, 2, 0);
    timeOfDaySlider.setMajorTickUnit(1);
    timeOfDaySlider.setMinorTickCount(0);
    timeOfDaySlider.setSnapToTicks(true);
    timeOfDaySlider.setShowTickMarks(true);
    timeOfDaySlider.setShowTickLabels(true);

    Label[] timeLabelsArr = {
        new Label("Morning        "),
        new Label("    Evening          "),
        new Label("      Night")
    };

    HBox timeLabels = new HBox();
    timeLabels.setAlignment(Pos.CENTER);
    timeLabels.setSpacing(0);

    for (Label lbl : timeLabelsArr) {
      lbl.setMaxWidth(Double.MAX_VALUE);
      lbl.setAlignment(Pos.CENTER);
      HBox.setHgrow(lbl, Priority.ALWAYS);
      timeLabels.getChildren().add(lbl);
    }

    VBox timeBox = new VBox(5,
        new Label("Time of Day:"),
        timeOfDaySlider,
        timeLabels
    );

    timeOfDaySlider.valueProperty().addListener((obs, oldVal, newVal) -> {
      String[] times = {"Morning", "Evening", "Night"};
      demoControlFacade.setTimeOfDay(times[newVal.intValue()]);
      plantCareService.update();
      mainView.refreshCurrentScreen();
      log.debug("User changed time of day to {}", newVal.intValue());
    });

    weatherSlider = new Slider(0, 5, 2);
    weatherSlider.setMajorTickUnit(1);
    weatherSlider.setMinorTickCount(0);
    weatherSlider.setSnapToTicks(true);
    weatherSlider.setShowTickMarks(true);
    weatherSlider.setShowTickLabels(true);

    Label[] weatherLabelsArr = {
        new Label("Cloudy"),
        new Label("Raining"),
        new Label("Foggy"),
        new Label("Sunny"),
        new Label("Windy"),
        new Label("Snowing")
    };

    HBox weatherLabels = new HBox();
    weatherLabels.setPadding(new Insets(0, 5, 0, 5));
    weatherLabels.setAlignment(Pos.CENTER);
    weatherLabels.setSpacing(0);

    for (Label lbl : weatherLabelsArr) {
      HBox.setHgrow(lbl, Priority.ALWAYS);
      lbl.setMaxWidth(Double.MAX_VALUE);
      lbl.setAlignment(Pos.CENTER);
      weatherLabels.getChildren().add(lbl);
    }

    VBox weatherBox = new VBox(5,
        new Label("Weather:"),
        weatherSlider,
        weatherLabels
    );

    weatherSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
      int index = newVal.intValue();
      Weather[] weathers = Weather.values();
      if (index >= 0 && index < weathers.length) {
        demoControlFacade.setWeather(weathers[index]);
        log.debug("User changed weather to: {}", weathers[index]);
      }
    });

    plantSelector = new ComboBox<>(
        FXCollections.observableArrayList(plantCareService.getPlants())
    );
    plantSelector.setPromptText("Select Plant");
    plantSelector.setConverter(new StringConverter<>() {
      @Override
      public String toString(Plant p) {
        return p == null ? "" : p.getName();
      }

      @Override
      public Plant fromString(String string) {
        return null;
      }
    });

    Button waterButton = new Button("Water Plant");
    waterButton.setOnAction(e -> {
      Plant selected = plantSelector.getValue();
      log.info("User initiated watering for plant: '{}'", selected.getName());
      if (selected != null) {
        if (selected.needsWatering()) {
          plantCareService.waterPlant(selected);
        } else {
          plantCareService.waterPlantTo(selected, (int) (selected.getMoistureLevel() + 20));
        }
        plantCareService.update();
        mainView.refreshCurrentScreen();
      } else {
        new Alert(Alert.AlertType.WARNING, "Please select a plant.").showAndWait();
      }
    });

    Button resetButton = new Button("Reset Simulation");
    resetButton.setOnAction(e -> {
      log.info("User clicked 'Reset Simulation'.");
      demoControlFacade.reset();

      List<Plant> all = new ArrayList<>(plantCareService.getAllPlants());

      for (Plant p : all) {
        plantCareService.removePlant(p);
      }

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

      daySlider.setValue(0);
      timeOfDaySlider.setValue(0);
      weatherSlider.setValue(2);

      plantCareService.update();
      mainView.refreshCurrentScreen();
      refreshPlants();
      mainView.showPlantOverview();
      log.info("Reset succeeded.");
    });


    Label warningTitle = new Label("Warnings");
    warningTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

    ScrollPane warningScrollPane = new ScrollPane(warningBox);
    warningScrollPane.setFitToWidth(true);
    warningScrollPane.setPrefHeight(100);
    warningScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    root.getChildren()
        .addAll(dayBox, timeBox, weatherBox, plantSelector, waterButton,
            resetButton, warningTitle, warningScrollPane); // Use the ScrollPane here
    refreshPlants();
    updateWarningsDisplay();
  }

  /**
   * Returns the root VBox that contains all control elements.
   *
   * @return the main container VBox for the control interface
   */
  public VBox getView() {
    return root;
  }

  /**
   * Refreshes the list of plants in the plant selector ComboBox.
   */
  public void refreshPlants() {
    plantSelector.getItems().setAll(plantCareService.getPlants());
  }

  /**
   * Updates the display of non-critical care warnings in the control panel.
   * This method is called whenever the UI is refreshed.
   */
  public void updateWarningsDisplay() {
    warningBox.getChildren().clear();
    boolean hasWarnings = false;

    for (Plant plant : plantCareService.getAllPlants()) {
      List<CareWarningType> warnings = plantCareService.getWarnings(plant);

      if (!warnings.isEmpty()) {
        hasWarnings = true;
        Label plantLabel = new Label(plant.getName() + ":");
        plantLabel.setStyle("-fx-font-weight: bold;");
        warningBox.getChildren().add(plantLabel);

        for (CareWarningType warning : warnings) {
          Label warningLabel = new Label("  • " + warning.getWarningMessage());
          warningLabel.setWrapText(true);
          warningBox.getChildren().add(warningLabel);
        }
      }
    }

    if (!hasWarnings) {
      warningBox.getChildren().add(new Label("All plants are healthy."));
    }
  }
}