package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.DemoControlFacade;
import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * Main view that manages the primary UI layout for the Smart Plant Care System.
 * Contains the plant overview screen, add plant screen, and plant detail screen.
 * Also manages the control panel displayed on the right side.
 */
public class MainView {

  private final BorderPane root;
  private final ControlInterface controlInterface;
  private final Stage primaryStage;

  private final DemoControlFacade demoControlFacade;
  private final PlantCareService plantCareService;

  private ScreenType currentScreen;
  private String lastPlant;

  public enum ScreenType { OVERVIEW, ADDPLANT, DETAILS }

  /**
   * Main view that manages the primary UI layout for the Smart Plant Care System.
   * Contains the plant overview screen, add plant screen, and plant detail screen.
   * Also manages the control panel displayed on the right side.
   */
  public MainView(Stage primaryStage, DemoControlFacade demoControlFacade, PlantCareService plantCareService) {
    this.primaryStage = primaryStage;
    this.demoControlFacade = demoControlFacade;
    this.plantCareService = plantCareService;

    this.root = new BorderPane();
    this.controlInterface = new ControlInterface(demoControlFacade, plantCareService, this);

    this.currentScreen = ScreenType.OVERVIEW;

    root.setRight(controlInterface.getView());

    showPlantOverview();

    Scene scene = new Scene(root, 1200, 800);
    primaryStage.setScene(scene);
    primaryStage.setTitle("PlantCare App");
    primaryStage.show();
  }

  public MainView(DemoControlFacade demoControlFacade, PlantCareService plantCareService) {
    this.demoControlFacade = demoControlFacade;
    this.plantCareService = plantCareService;
    this.primaryStage = null;

    this.root = new BorderPane();
    this.controlInterface = new ControlInterface(demoControlFacade, plantCareService, this);

    this.currentScreen = ScreenType.OVERVIEW;
    this.root.setRight(controlInterface.getView());
    showPlantOverview();
  }

  /**
   * Shows the plant overview screen in the center area.
   */
  public void showPlantOverview() {
    PlantOverviewScreen overview = new PlantOverviewScreen(plantCareService, this);
    root.setCenter(overview.getView());
    controlInterface.refreshPlants();
    currentScreen = ScreenType.OVERVIEW;
  }

  /**
   * Shows the form for adding a new plant in the center area.
   */
  public void showAddPlantForm() {
    AddPlantScreen addPlantScreen = new AddPlantScreen(plantCareService, demoControlFacade ,this);
    root.setCenter(addPlantScreen.getView());
    controlInterface.refreshPlants();
    currentScreen = ScreenType.ADDPLANT;
  }

  /**
   * Shows detailed information for a specific plant in the center area.
   *
   * @param plantName the name of the plant to show details for
   */
  public void showPlantDetail(String plantName) {
    PlantDetailScreen detailScreen = new PlantDetailScreen(plantCareService, plantName, this);
    root.setCenter(detailScreen.getView());
    controlInterface.refreshPlants();
    currentScreen = ScreenType.DETAILS;
    lastPlant = plantName;
  }

  /**
   * Refreshes the currently displayed screen. This method is called by other components
   * (like ControlInterface) to trigger a UI update after a change in the application state.
   */
  public void refreshCurrentScreen() {
    ScreenType screen = getCurrentScreen();
    switch (screen) {
      case OVERVIEW -> showPlantOverview();
      case ADDPLANT -> showAddPlantForm();
      case DETAILS -> showPlantDetail(getLastPlant());
      default -> showPlantOverview();
    }

    controlInterface.refreshPlants();
    controlInterface.updateWarningsDisplay();
    currentScreen = screen;
  }

  public String getLastPlant() {
    return lastPlant;
  }

  public ScreenType getCurrentScreen() {
    return currentScreen;
  }

  public Parent getView() {
    return root;
  }
}
