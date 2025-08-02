package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.DemoControlFacade;
import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareInstruction;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import de.hhn.it.devtools.apis.plantcare.PlantSpecies;
import de.hhn.it.devtools.apis.plantcare.Weather;
import de.hhn.it.devtools.components.plantcare.MoistureSensor;
import de.hhn.it.devtools.components.plantcare.TemperatureSensor;
import java.net.URL;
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.StringConverter;

/**
 * ControlInterface is the GUI panel that allows users to interact with the plant care system.
 * It provides controls for selecting a plant, setting environmental parameters (day, time, weather),
 * and triggering actions such as watering the selected plant or resetting the simulation.
 */
public class ControlInterface {

  private final VBox root;
  private final DemoControlFacade demoControlFacade;
  private final PlantCareService plantCareService;
  private final MainView mainView;

  private final Slider daySlider;
  private final Slider timeOfDaySlider;
  private final Slider weatherSlider;

  private final ComboBox<Plant> plantSelector;
  private final VBox warningBox = new VBox();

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

    // Add image below the title
    ImageView imageView = null;
    try{
      URL iconUrl = getClass().getResource("/plantcare/ControlInterface.png");
      if (iconUrl != null) {
        Image image = new Image(iconUrl.toExternalForm());
        imageView = new ImageView(image);
        imageView.setFitWidth(240);
        imageView.setFitHeight(160);
        root.getChildren().add(imageView);
      } else {
        System.err.println("ControlInterface.png not found on classpath; skipping header image.");
      }
    } catch (Exception e) {
      System.err.println("Failed to load ControlInterface.png: " + e.getMessage());
    }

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
      plantCareService.simulate();
      refreshCurrentScreen();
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
      plantCareService.simulate();
      refreshCurrentScreen();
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
      if (selected != null) {
        if (selected.needsWatering()) {
          plantCareService.waterPlant(selected);
          plantCareService.update();
          refreshCurrentScreen();
        } else {
          plantCareService.waterPlantTo(selected, (int) (selected.getMoistureLevel() + 20));
          plantCareService.update();
          refreshCurrentScreen();
        }

      } else {
        new Alert(Alert.AlertType.WARNING, "Please select a plant.").showAndWait();
      }
    });

    Button resetButton = new Button("Reset Simulation");
    resetButton.setOnAction(e -> {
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

      daySlider.setValue(0);
      timeOfDaySlider.setValue(0);
      weatherSlider.setValue(2);

      plantCareService.update();
      refreshPlants();
      mainView.showPlantOverview();
    });


    Label warningTitle = new Label("Warnungen");
    warningTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
    warningBox.setSpacing(5);

    root.getChildren()
        .addAll(dayBox, timeBox, weatherBox, plantSelector, waterButton,
            resetButton, warningTitle, warningBox);
    refreshPlants();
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

  public void refreshCurrentScreen() {
    MainView.ScreenType screen = mainView.getCurrentScreen();
    switch (screen) {
      case OVERVIEW -> mainView.showPlantOverview();
      case ADDPLANT -> mainView.showAddPlantForm();
      case DETAILS -> mainView.showPlantDetail(mainView.getLastPlant());
      default -> mainView.showPlantOverview();
    }

    ConditionWarningPopupHelper.showWarnings(new ArrayList<>(plantCareService.getPlants()), plantCareService);
  }

  public void updateWarnings(List<String> warnings) {
    warningBox.getChildren().clear();
    if (warnings.isEmpty()) {
      warningBox.getChildren().add(new Label("Alle Pflanzen sind gesund."));
    } else {
      for (String warning : warnings) {
        warningBox.getChildren().add(new Label(warning));
      }
    }
  }
}