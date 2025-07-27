package de.hhn.it.devtools.javafx.petfeeder.controllers;

import de.hhn.it.devtools.apis.petfeederservice.*;
import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.components.petfeederservice.PetFeederControllerService;
import de.hhn.it.devtools.javafx.controllers.Controller;
import de.hhn.it.devtools.javafx.petfeeder.helper.PersistenceManager;
import de.hhn.it.devtools.javafx.petfeeder.view.PetFeederController;
import de.hhn.it.devtools.javafx.petfeeder.view.newFeederScreenController;
import de.hhn.it.devtools.javafx.petfeeder.viewmodel.PetFeederViewModel;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Paths;
import java.time.LocalTime;
import java.util.*;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PetFeederServiceController extends Controller implements Initializable {
  private static final org.slf4j.Logger logger =
          org.slf4j.LoggerFactory.getLogger(PetFeederServiceController.class);
  private final PersistenceManager persistenceManager;
  private final AdminPetFeederService adminPetFeederService;
  @FXML
  ListView<PetFeederConfiguration> feederListView;
  @FXML
  AnchorPane controlAnchorPane;
  @FXML
  Button newFeederButton;
  Node actualControlAnchorPaneNode;
  Label pleaseSelectLabel;
  List<PetFeederConfiguration> configurations;
  ObservableList<PetFeederConfiguration> observableConfigurations;
  PetFeederConfiguration actualFeeder;
  private PetFeederService petFeederService;
  private Map<UUID, PetFeederController> id2PetFeederControllerMap;

  public PetFeederServiceController() {
    persistenceManager = new PersistenceManager(Paths.get("./petfeeder.ser"));
    AdminPetFeederService adminPetFeederServiceImpl = new PetFeederControllerService();
    adminPetFeederService = adminPetFeederServiceImpl;
    petFeederService = (PetFeederService) adminPetFeederServiceImpl;
    observableConfigurations = FXCollections.observableArrayList();
    id2PetFeederControllerMap = new HashMap<>();
    pleaseSelectLabel = new Label("Please select a Pet Feeder");

    try {
      loadConfigurationOrAddDemoData();
    } catch (IOException | ClassNotFoundException e) {
      throw new RuntimeException(e);
    }

    configurations = petFeederService.getPetFeeders();
    logger.info("Service has {} descriptors.", configurations.size());
    observableConfigurations.clear();
    observableConfigurations.addAll(configurations);
  }

  private void loadConfigurationOrAddDemoData() throws IOException, ClassNotFoundException {
    if (persistenceManager.doesExist()) {
      ServiceState state = persistenceManager.load();
      adminPetFeederService.loadState(state);
      configurations = petFeederService.getPetFeeders();
      observableConfigurations.setAll(configurations);
    } else {
      try {
        PetFeederConfiguration descriptor1 =
                new PetFeederConfiguration("kitchen", "joe", UUID.randomUUID(), 3, LocalTime.now(),
                        FoodType.MIXED, 20, new ArrayList<>(), new ArrayList<>(), State.ACTIVE);
        adminPetFeederService.addPetFeeder(descriptor1);
        PetFeederConfiguration descriptor2 =
                new PetFeederConfiguration("living room", "bello", UUID.randomUUID(), 2,
                        LocalTime.now(), FoodType.WET, 80, new ArrayList<>(), new ArrayList<>(), State.ACTIVE);
        adminPetFeederService.addPetFeeder(descriptor2);
        PetFeederConfiguration descriptor3 =
                new PetFeederConfiguration("bedroom", "blub blub", UUID.randomUUID(), 0, LocalTime.now(),
                        FoodType.FLAKES, 100, new ArrayList<>(), new ArrayList<>(), State.ACTIVE);
        adminPetFeederService.addPetFeeder(descriptor3);
        configurations = petFeederService.getPetFeeders();

        configurations.forEach((d) -> observableConfigurations.add(d));
      } catch (IllegalParameterException e) {
        e.printStackTrace();
      }
      persistCurrentState();
    }
  }

  private void persistCurrentState() {
    logger.debug("persistCurrentState: - ");
    try {
      persistenceManager.save(adminPetFeederService.getStateForSave());
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  public Runnable getPersistenceRunnable() {
    return this::persistCurrentState;
  }

  private PetFeederController getPetFeederController(PetFeederConfiguration configuration) {
    if (configuration == null) {
      return null;
    }
    if (!id2PetFeederControllerMap.containsKey(configuration.id())) {
      PetFeederViewModel viewModel = new PetFeederViewModel(configuration, petFeederService, getPersistenceRunnable());
      Runnable onDelete = () -> {
        observableConfigurations.remove(configuration);
        controlAnchorPane.getChildren().clear();
        controlAnchorPane.getChildren().add(pleaseSelectLabel);
      };
      id2PetFeederControllerMap.put(configuration.id(), new PetFeederController(viewModel, onDelete));
    }
    return id2PetFeederControllerMap.get(configuration.id());
  }

  @Override
  public void initialize(final URL location, final ResourceBundle resources) {
    feederListView.setItems(observableConfigurations);
    feederListView.getSelectionModel().selectedItemProperty()
            .addListener((observable, oldValue, newValue) -> switchPetFeeder(oldValue, newValue));
    feederListView.setCellFactory((list) -> new PetFeederCell());

    actualControlAnchorPaneNode = pleaseSelectLabel;
    controlAnchorPane.getChildren().add(pleaseSelectLabel);
  }

  private void switchPetFeeder(final PetFeederConfiguration oldValue, final PetFeederConfiguration newValue) {
    if (newValue == null || newValue == oldValue) {
      return;
    }
    controlAnchorPane.getChildren().clear();
    actualFeeder = newValue;
    PetFeederController actualPetFeederController = getPetFeederController(newValue);
    actualControlAnchorPaneNode = actualPetFeederController;
    controlAnchorPane.getChildren().add(actualPetFeederController);

    AnchorPane.setTopAnchor(actualPetFeederController, 0.0);
    AnchorPane.setBottomAnchor(actualPetFeederController, 0.0);
    AnchorPane.setLeftAnchor(actualPetFeederController, 0.0);
    AnchorPane.setRightAnchor(actualPetFeederController, 0.0);
  }

  private void raiseExceptionToUi(final Exception e, final String header) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle("Error");
    alert.setHeaderText(header);
    alert.setContentText(e.getMessage());
    alert.showAndWait();
  }

  private class PetFeederCell extends ListCell<PetFeederConfiguration> {
    @Override
    protected void updateItem(final PetFeederConfiguration item, final boolean empty) {
      super.updateItem(item, empty);
      Label label = new Label();
      if (item != null) {
        label.setText(item.name());
      }
      setGraphic(label);
    }
  }
  @FXML
  public void addNewFeeder(ActionEvent event) {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/petfeeder/NewFeederScreen.fxml"));
      Runnable refreshList = () -> {
        observableConfigurations.setAll(petFeederService.getPetFeeders());
        persistCurrentState();
      };
      newFeederScreenController newScreen = new newFeederScreenController(adminPetFeederService, refreshList);
      loader.setControllerFactory(param -> newScreen);
      loader.setRoot(newScreen);
      loader.setController(newScreen);
      Scene scene = new Scene(loader.load());
      Stage stage = new Stage();
      stage.setTitle("new Feeder");
      stage.setScene(scene);
      stage.initModality(Modality.APPLICATION_MODAL);
      stage.showAndWait();
    } catch (IOException e) {
      raiseExceptionToUi(e, "Failed to open New Feeder Screen");
    }
  }
}