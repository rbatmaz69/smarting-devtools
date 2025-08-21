package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import de.hhn.it.devtools.components.plantcare.MoistureSensor;
import de.hhn.it.devtools.components.plantcare.TemperatureSensor;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * UI screen for adding a new plant to the system.
 * Provides input fields for plant name, location, species selection,
 * optional image upload, and customizable care parameters.
 */
public class AddPlantScreen {

  private static final Logger log = LoggerFactory.getLogger(AddPlantScreen.class);
  private final VBox root = new VBox(15);
  private final PlantCareService plantCareService;
  private final DemoControlFacade demoControlFacade;
  private final MainView mainView;

  private File selectedImageFile = null;

  /**
   * Constructs the AddPlantScreen UI with all necessary input controls.
   *
   * @param plantCareService service to manage plant data and registration
   * @param mainView         reference to main UI for navigation callbacks
   */
  public AddPlantScreen(PlantCareService plantCareService, DemoControlFacade demoControlFacade, MainView mainView) {
    this.plantCareService = plantCareService;
    this.demoControlFacade = demoControlFacade;
    this.mainView = mainView;

    root.setPadding(new Insets(20));
    root.setAlignment(Pos.TOP_CENTER);

    // Eingabefelder für Name und Location
    TextField nameField = new TextField();
    nameField.setPromptText("Plant name");

    TextField locationField = new TextField();
    locationField.setPromptText("Location");

    // ComboBox für predefined PlantSpecies
    ComboBox<PlantSpecies> speciesComboBox = new ComboBox<>();
    speciesComboBox.getItems().addAll(createPredefinedSpecies());
    speciesComboBox.setPromptText("Select Plant Species");

    // Bild-Upload
    ImageView imageView = new ImageView();
    imageView.setFitWidth(100);
    imageView.setFitHeight(100);
    imageView.setPreserveRatio(true);

    Button uploadButton = new Button("Upload");
    uploadButton.setOnAction(e -> {
      FileChooser fileChooser = new FileChooser();
      fileChooser.getExtensionFilters().add(
          new FileChooser.ExtensionFilter("Image files", "*.jpg", "*.jpeg", "*.png")
      );
      File file = fileChooser.showOpenDialog(null);
      if (file != null) {
        selectedImageFile = file;
        imageView.setImage(new Image(file.toURI().toString()));
      }
    });

    // Individuelle Werte Felder (optional)
    TextField minTempField = new TextField();
    minTempField.setPromptText("Min Temperature");

    TextField maxTempField = new TextField();
    maxTempField.setPromptText("Max Temperature");

    TextField idealMoistureField = new TextField();
    idealMoistureField.setPromptText("Ideal Moisture");

    TextField wateringIntervalField = new TextField();
    wateringIntervalField.setPromptText("Watering Interval (days)");

    TextArea careInstructions = new TextArea();
    careInstructions.setPromptText("Custom Care Instructions");

    // Buttons
    Button saveButton = new Button("+ ADD PLANT");
    saveButton.setOnAction(e -> {
      String name = nameField.getText();
      String location = locationField.getText();
      PlantSpecies species = speciesComboBox.getValue();

      if (name.isBlank() || location.isBlank() || species == null) {
        showAlert("Please fill in all required fields and select a species.");
        return;
      }

      try {
        // Falls individuelle Werte angegeben sind, ansonsten Werte aus Species verwenden
        double minTemp = minTempField.getText().isBlank() ? species.getMinIdealTemperature() :
            Double.parseDouble(minTempField.getText());
        double maxTemp = maxTempField.getText().isBlank() ? species.getMaxIdealTemperature() :
            Double.parseDouble(maxTempField.getText());
        double idealMoisture = idealMoistureField.getText().isBlank() ? species.getIdealMoisture() :
            Double.parseDouble(idealMoistureField.getText());
        int wateringInterval = wateringIntervalField.getText().isBlank() ?
            species.getCareInstruction().getWateringIntervalDays() :
            Integer.parseInt(wateringIntervalField.getText());
        String instructions = careInstructions.getText();

        PlantCareInstruction instruction =
            new PlantCareInstruction(idealMoisture, wateringInterval);
        PlantSpecies customSpecies =
            new PlantSpecies(species.getName(), instruction, minTemp, maxTemp, idealMoisture);

        Plant plant = new Plant(name, customSpecies, location);

        if (selectedImageFile != null) {
          plant.setImagePath(selectedImageFile.toURI().toString());
        }
        plant.setCustomInstructions(instructions);

        MoistureSensor moist = new MoistureSensor();
        moist.setCurrentMoisture(customSpecies.getIdealMoisture());

        demoControlFacade.registerPlant(plant, moist, new TemperatureSensor());
        mainView.showPlantOverview();
        log.info("User successfully added new plant: '{}'", plant.getName());
      } catch (NumberFormatException ex) {
        log.warn("User input validation failed for new plant '{}': {}", name, ex.getMessage());
        showAlert("Temperature, moisture, and interval must be numeric.");
      }
    });

    Button cancelButton = new Button("Cancel");
    cancelButton.setOnAction(e -> mainView.showPlantOverview());

    HBox tempBox = new HBox(10, minTempField, maxTempField);
    tempBox.setAlignment(Pos.CENTER);

    VBox imageBox = new VBox(5, uploadButton, imageView);
    imageBox.setAlignment(Pos.CENTER);

    root.getChildren().addAll(
        nameField,
        locationField,
        speciesComboBox,
        imageBox,
        tempBox,
        idealMoistureField,
        wateringIntervalField,
        careInstructions,
        saveButton,
        cancelButton
    );
  }

  /**
   * Creates a list of predefined plant species with their care instructions.
   *
   * @return list of predefined PlantSpecies
   */
  private List<PlantSpecies> createPredefinedSpecies() {
    PlantCareInstruction tulipCare = new PlantCareInstruction(0.5, 3);
    PlantCareInstruction cactusCare = new PlantCareInstruction(0.1, 14);
    PlantCareInstruction aloeCare = new PlantCareInstruction(0.2, 7);
    PlantCareInstruction lotusCare = new PlantCareInstruction(0.3, 5);
    PlantCareInstruction lavenderCare = new PlantCareInstruction(0.4, 4);
    PlantCareInstruction fernCare = new PlantCareInstruction(0.4, 7);
    PlantCareInstruction orchidCare = new PlantCareInstruction(0.3, 5);
    PlantCareInstruction customCare = new PlantCareInstruction(0, 0);

    PlantSpecies tulip = new PlantSpecies("Tulip", tulipCare, 15.0, 25.0, 60.0);
    PlantSpecies cactus = new PlantSpecies("Cactus", cactusCare, 20.0, 35.0, 30.0);
    PlantSpecies aloeVera = new PlantSpecies("Aloe Vera", aloeCare, 18.0, 28.0, 40.0);
    PlantSpecies lotus = new PlantSpecies("Lotus", lotusCare, 16.0, 26.0, 70.0);
    PlantSpecies lavender = new PlantSpecies("Lavender", lavenderCare, 14.0, 24.0, 50.0);
    PlantSpecies fern = new PlantSpecies("Fern", fernCare, 18.0, 22.0, 70.0);
    PlantSpecies orchid = new PlantSpecies("Orchid", orchidCare, 16.0, 28.0, 65.0);
    PlantSpecies custom = new PlantSpecies("Custom", customCare, -50, 50.0, 50.0);

    return List.of(tulip, cactus, aloeVera, lotus, lavender, fern, orchid, custom);
  }

  /**
   * Shows a warning alert dialog with the specified message.
   *
   * @param msg the message to display in the alert
   */
  private void showAlert(String msg) {
    Alert alert = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
    alert.showAndWait();
  }

  /**
   * Returns the root VBox containing the UI elements for this screen.
   *
   * @return the root VBox
   */
  public VBox getView() {
    return root;
  }
}
