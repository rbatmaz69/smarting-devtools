package de.hhn.it.devtools.javafx.petfeeder.controllers;

import de.hhn.it.devtools.apis.petfeederservice.*;
import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.components.petfeederservice.PetFeederControllerService;
import de.hhn.it.devtools.javafx.petfeeder.helper.PersistenceManager;
import de.hhn.it.devtools.javafx.petfeeder.view.PetFeederController;
import de.hhn.it.devtools.javafx.petfeeder.viewmodel.PetFeederViewModel;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Paths;
import java.time.LocalTime;
import java.util.*;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.AnchorPane;

public class PetFeederServiceController implements Initializable {
  private static final org.slf4j.Logger logger =
          org.slf4j.LoggerFactory.getLogger(PetFeederServiceController.class);
  private final PersistenceManager persistenceManager;
  private final AdminPetFeederService adminPetFeederService;
  @FXML
  ListView<PetFeederConfiguration> feederListView;
  @FXML
  AnchorPane controlAnchorPane;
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
      for (PetFeederConfiguration configuration : state.getPetFeederConfigurationList()) {
        try {
          adminPetFeederService.addPetFeeder(configuration);
        } catch (IllegalParameterException e) {
          throw new RuntimeException(e);
        }
      }
    } else {
      try {
        PetFeederConfiguration descriptor1 =
                new PetFeederConfiguration("kitchen", "joe", UUID.randomUUID(), 3, LocalTime.now(), FoodType.MIXED, 70, new ArrayList<>(), new FeedingInterval());
        adminPetFeederService.addPetFeeder(descriptor1);
        PetFeederConfiguration descriptor2 =
                new PetFeederConfiguration("living room", "bello", UUID.randomUUID(), 2, LocalTime.now(), FoodType.WET, 80, new ArrayList<>(), new FeedingInterval());
        adminPetFeederService.addPetFeeder(descriptor2);
        PetFeederConfiguration descriptor3 =
                new PetFeederConfiguration("bedroom", "blub blub", UUID.randomUUID(), 0, LocalTime.now(), FoodType.FLAKES, 100, new ArrayList<>(), new FeedingInterval());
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

  private PetFeederController getPetFeederController(PetFeederConfiguration configuration) {
    if (!id2PetFeederControllerMap.containsKey(configuration.id())) {
      PetFeederViewModel viewModel = new PetFeederViewModel(configuration, petFeederService);
      id2PetFeederControllerMap.put(configuration.id(),
              new PetFeederController(viewModel));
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

  private void switchPetFeeder(final PetFeederConfiguration oldValue,
                               final PetFeederConfiguration newValue) {
    assert newValue != null;
    assert newValue != oldValue;

    controlAnchorPane.getChildren().clear();
    actualFeeder = newValue;
    PetFeederController actualPetFeederController = getPetFeederController(newValue);
    actualControlAnchorPaneNode = actualPetFeederController;
    controlAnchorPane.getChildren().add(actualPetFeederController);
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
}