package de.hhn.it.devtools.javafx.petfeeder.view;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.javafx.petfeeder.custom.DailyFeeding;
import de.hhn.it.devtools.javafx.petfeeder.custom.IntervalFeeding;
import de.hhn.it.devtools.javafx.petfeeder.viewmodel.PetFeederViewModel;
import java.io.IOException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;

public class PetFeederController extends AnchorPane {
  private static final org.slf4j.Logger logger =
      org.slf4j.LoggerFactory.getLogger(PetFeederController.class);

  private final PetFeederViewModel viewModel;

  @FXML
  Label nameLabel;
  @FXML
  Label locationLabel;
  @FXML
  Label stateLabel;
  @FXML
  Label foodTypeLabel;
  @FXML
  Label foodCapacityLabel;
  @FXML
  Button dispenseNowButton;
  @FXML
  Label dailyFeedingTimeLabel;
  @FXML
  Label dailyFeedingDispensedLabel;
  @FXML
  Label intervalFeedingStartLabel;
  @FXML
  Label intervalFeedingEndLabel;
  @FXML
  Label intervalFeedingIntervalLabel;
  @FXML
  Label intervalFeedingDispensedLabel;
  @FXML
  private ToggleGroup feedingToggleGroup;
  @FXML
  RadioButton dailyFeedingRadioButton;
  @FXML
  RadioButton intervalFeedingRadioButton;
  @FXML
  TextField dailyFeedingTimeTextField;
  @FXML
  Button addDailyFeedingTimeButton;
  @FXML
  TextField intervalFeedingStartTextField;
  @FXML
  TextField intervalFeedingEndTextField;
  @FXML
  TextField intervalFeedingIntervalTextField;
  @FXML
  Label intervalFeedingIntervalTextFieldLabel;
  @FXML
  Button addIntervalFeedingTimeButton;
  @FXML
  Button DeleteFeederButton;
  @FXML
  private TableView<DailyFeeding> dailyFeedingTable;
  @FXML
  private TableColumn<DailyFeeding, String> dailyTimeColumn;
  @FXML
  private TableColumn<DailyFeeding, String> dailyFoodDispensedColumn;
  @FXML
  private TableView<IntervalFeeding> intervalFeedingTable;
  @FXML
  private TableColumn<IntervalFeeding, String> intervalStartTimeColumn;
  @FXML
  private TableColumn<IntervalFeeding, String> intervalEndTimeColumn;
  @FXML
  private TableColumn<IntervalFeeding, String> intervalColumn;
  @FXML
  private TableColumn<IntervalFeeding, String> intervalFoodDispensedColumn;

  private final ObservableList<DailyFeeding> dailyFeedings = FXCollections.observableArrayList();
  private final ObservableList<IntervalFeeding> intervalFeedings = FXCollections.observableArrayList();

  @FXML
  public void initialize() {
    feedingToggleGroup = new ToggleGroup();
    dailyFeedingRadioButton.setToggleGroup(feedingToggleGroup);
    intervalFeedingRadioButton.setToggleGroup(feedingToggleGroup);

    dailyFeedingTable.setEditable(false);
    dailyTimeColumn.setReorderable(false);
    dailyFoodDispensedColumn.setReorderable(false);
    intervalFeedingTable.setEditable(false);
    intervalStartTimeColumn.setReorderable(false);
    intervalEndTimeColumn.setReorderable(false);
    intervalColumn.setReorderable(false);
    intervalFoodDispensedColumn.setReorderable(false);

    dailyTimeColumn.setCellValueFactory(new PropertyValueFactory<>("time"));
    dailyFoodDispensedColumn.setCellValueFactory(new PropertyValueFactory<>("foodDispensed"));
    dailyFeedingTable.setItems(dailyFeedings);

    intervalStartTimeColumn.setCellValueFactory(new PropertyValueFactory<>("start"));
    intervalEndTimeColumn.setCellValueFactory(new PropertyValueFactory<>("end"));
    intervalColumn.setCellValueFactory(new PropertyValueFactory<>("interval"));
    intervalFoodDispensedColumn.setCellValueFactory(new PropertyValueFactory<>("foodDispensed"));
    intervalFeedingTable.setItems(intervalFeedings);

    // Example: add feedings
    dailyFeedings.add(new DailyFeeding("10:00", "\uD83D\uDFE9")); //green square -> dispensed
    dailyFeedings.add(new DailyFeeding("18:00", "\uD83D\uDFE5")); //red square -> not dispensed
    intervalFeedings.add(new IntervalFeeding("08:00", "10:00", "120",
            "\uD83D\uDFE9 \uD83D\uDFE9 \uD83D\uDFE8 \uD83D\uDFE5")); //green, green, yellow, red -> dispensed 2 out of 4
  }

  /**
   * Constructor.
   */
  public PetFeederController(PetFeederViewModel viewModel) {
    logger.info("Creating PetFeederController for {}", viewModel);
    this.viewModel = viewModel;
    FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/fxml/petfeeder/PetFeederControl.fxml"));
    loader.setRoot(this);
    loader.setController(this);

    try {
      loader.load();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    nameLabel.textProperty().bind(viewModel.nameProperty());
    locationLabel.textProperty().bind(viewModel.locationProperty());
    stateLabel.textProperty().bind(viewModel.stateProperty().asString());
    foodTypeLabel.textProperty().bind(viewModel.foodTypeProperty().asString());
    foodCapacityLabel.textProperty().bind(viewModel.foodCapacityProperty().asString());
    dailyFeedingTable.setItems(viewModel.dailyFeedingsProperty());
    intervalFeedingTable.setItems(viewModel.intervalFeedingsProperty());
    initialize();
  }

  private void raiseExceptionToUi(final Exception e, final String header) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle("Error");
    alert.setHeaderText(header);
    alert.setContentText(e.getMessage());
    alert.showAndWait();
  }

  public void onSwitchOn(ActionEvent event) {
    try {
      viewModel.switchOn();
    } catch (IllegalParameterException | IllegalStateException e) {
      raiseExceptionToUi(e, "Error while switching on the pet feeder");
    }
  }

  public void onDispenseNowButtonClicked(ActionEvent event) {
    try {
      viewModel.dispenseFood();
    } catch (IllegalParameterException | IllegalStateException e) {
      raiseExceptionToUi(e, "Error while dispensing food");
    }
  }

  public void onSwitchOff(ActionEvent event) {
    try {
      viewModel.switchOff();
    } catch (IllegalParameterException | IllegalStateException e) {
      raiseExceptionToUi(e, "Error while switching off the pet feeder");
    }
  }
}
