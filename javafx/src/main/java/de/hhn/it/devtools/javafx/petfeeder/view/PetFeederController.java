package de.hhn.it.devtools.javafx.petfeeder.view;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.State;
import de.hhn.it.devtools.javafx.petfeeder.custom.DailyFeeding;
import de.hhn.it.devtools.javafx.petfeeder.custom.IntervalFeeding;
import de.hhn.it.devtools.javafx.petfeeder.viewmodel.PetFeederViewModel;
import java.io.IOException;

import java.time.LocalTime;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PetFeederController extends AnchorPane {
  private static final org.slf4j.Logger logger =
      org.slf4j.LoggerFactory.getLogger(PetFeederController.class);

  private final PetFeederViewModel viewModel;
  private final Runnable onDeleteCallback;

  @FXML
  Label nameLabel;
  @FXML
  Label locationLabel;
  @FXML
  private Spinner<Integer> dispenseAmountSpinner;
  @FXML
  Label stateLabel;
  @FXML
  Label foodTypeLabel;
  @FXML
  Label foodCapacityLabel;
  @FXML
  Label foodCapacityPercentLabel;
  @FXML
  Button switchPowerButton;
  @FXML
  Button cleanButton;
  @FXML
  Button editButton;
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
  Button dailyFeedingTimeButton;
  @FXML
  TextField intervalFeedingStartTextField;
  @FXML
  TextField intervalFeedingEndTextField;
  @FXML
  TextField intervalFeedingIntervalTextField;
  @FXML
  Label intervalFeedingIntervalTextFieldLabel;
  @FXML
  Button intervalFeedingButton;
  @FXML
  Button deleteFeederButton;
  @FXML
  private TableView<DailyFeeding> dailyFeedingTable;
  @FXML
  private TableColumn<DailyFeeding, String> dailyTimeColumn;
  @FXML
  private TableColumn<DailyFeeding, String> dailyFoodDispensedColumn;
  @FXML
  private TableColumn<DailyFeeding, Void> dailyDeleteColumn;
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
  @FXML
  private TableColumn<IntervalFeeding, Void> intervalDeleteColumn;

  @FXML
  public void initialize() {
    feedingToggleGroup = new ToggleGroup();
    dailyFeedingRadioButton.setToggleGroup(feedingToggleGroup);
    intervalFeedingRadioButton.setToggleGroup(feedingToggleGroup);
    SpinnerValueFactory<Integer> valueFactory =
            new SpinnerValueFactory.IntegerSpinnerValueFactory(10, 100, 10, 10); // min, max, initial, step
    dispenseAmountSpinner.setValueFactory(valueFactory);

    dailyFeedingTable.setEditable(false);
    dailyTimeColumn.setReorderable(false);
    dailyFoodDispensedColumn.setReorderable(false);
    intervalFeedingTable.setEditable(false);
    intervalStartTimeColumn.setReorderable(false);
    intervalEndTimeColumn.setReorderable(false);
    intervalColumn.setReorderable(false);
    intervalFoodDispensedColumn.setReorderable(false);

    dailyTimeColumn.setCellValueFactory(cellData -> cellData.getValue().timeProperty());
    dailyFoodDispensedColumn.setCellValueFactory(
        cellData -> cellData.getValue().foodDispensedProperty());
    dailyDeleteColumn.setCellFactory(col -> new TableCell<>() {
      private final Button deleteButton = new Button("❌");
      {
        deleteButton.setOnAction(event -> {
          DailyFeeding feeding = getTableView().getItems().get(getIndex());
          viewModel.dailyFeedingsProperty().remove(feeding);
        });
        deleteButton.setStyle("-fx-background-color: transparent; -fx-border-style: none; -fx-padding: 0;");
      }

      @Override
      protected void updateItem(Void item, boolean empty) {
        super.updateItem(item, empty);
        if (empty) {
          setGraphic(null);
        } else {
          setGraphic(deleteButton);
        }
      }
    });

    dailyFeedingTable.setItems(viewModel.dailyFeedingsProperty());
    dailyTimeColumn.setSortType(TableColumn.SortType.ASCENDING);
    dailyTimeColumn.setComparator(String::compareTo);
    dailyFeedingTable.getSortOrder().add(dailyTimeColumn);
    dailyFeedingTable.sort();
    dailyFeedingTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

    intervalStartTimeColumn.setCellValueFactory(cellData -> cellData.getValue().startProperty());
    intervalEndTimeColumn.setCellValueFactory(cellData -> cellData.getValue().endProperty());
    intervalColumn.setCellValueFactory(cellData -> cellData.getValue().intervalProperty());
    intervalFoodDispensedColumn.setCellValueFactory(
        cellData -> cellData.getValue().foodDispensedProperty());
    intervalDeleteColumn.setCellFactory(col -> new TableCell<>() {
      private final Button deleteButton = new Button("❌");

      {
        deleteButton.setOnAction(event -> {
          IntervalFeeding feeding = getTableView().getItems().get(getIndex());
          viewModel.intervalFeedingsProperty().remove(feeding);
        });
        deleteButton.setStyle(
            "-fx-background-color: transparent; -fx-border-style: none; -fx-padding: 0;");
      }

      @Override
      protected void updateItem(Void item, boolean empty) {
        super.updateItem(item, empty);
        if (empty) {
          setGraphic(null);
        } else {
          setGraphic(deleteButton);
        }
      }
    });
    dailyFeedingTable.setFixedCellSize(28);
    double headerHeight = 28;
    dailyFeedingTable.prefHeightProperty().bind(
        javafx.beans.binding.Bindings.createDoubleBinding(() -> {
          int rows = Math.max(1, dailyFeedingTable.getItems().size());
          return headerHeight + rows * dailyFeedingTable.getFixedCellSize();
        }, dailyFeedingTable.getItems())
    );

    intervalFeedingTable.setItems(viewModel.intervalFeedingsProperty());
    intervalStartTimeColumn.setSortType(TableColumn.SortType.ASCENDING);
    intervalStartTimeColumn.setComparator(String::compareTo);
    intervalFeedingTable.getSortOrder().add(intervalStartTimeColumn);
    intervalFeedingTable.sort();
    intervalFeedingTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    adjustIntervalFoodDispensedColumnWidth();
    viewModel.intervalFeedingsProperty()
        .addListener((javafx.collections.ListChangeListener<IntervalFeeding>) c -> {
          adjustIntervalFoodDispensedColumnWidth();
        });

    dailyFeedingTimeTextField.setDisable(true);
    dailyFeedingTimeButton.setDisable(true);
    intervalFeedingStartTextField.setDisable(true);
    intervalFeedingEndTextField.setDisable(true);
    intervalFeedingIntervalTextField.setDisable(true);
    intervalFeedingButton.setDisable(true);
    intervalFeedingIntervalTextFieldLabel.setTextFill(Color.GRAY);
    intervalFeedingTable.setFixedCellSize(28);
    intervalFeedingTable.prefHeightProperty().bind(
        javafx.beans.binding.Bindings.createDoubleBinding(() -> {
          int rows = Math.max(1, intervalFeedingTable.getItems().size());
          return headerHeight + rows * intervalFeedingTable.getFixedCellSize();
        }, intervalFeedingTable.getItems())
    );

    foodCapacityLabel.textProperty().addListener((obs, oldText, newText) -> {
      String text = newText.replaceAll("[^0-9]", "");
      if (!text.isEmpty()) {
        int value = Integer.parseInt(text);
        if (value == 20 || value == 10 || value == 0) {
          foodCapacityLabel.setTextFill(Color.RED);
          foodCapacityPercentLabel.setTextFill(Color.RED);
          raiseExceptionToUi(
                  new IllegalParameterException(
                          "Current food capacity (" + value + ") is low. Please refill."),
                  "Low Food Capacity");
        } else {
          foodCapacityLabel.setTextFill(Color.BLACK);
          foodCapacityPercentLabel.setTextFill(Color.BLACK);
        }
      }
    });

    viewModel.warningMessageProperty().addListener((obs, oldMsg, newMsg) -> {
      if (newMsg != null && !newMsg.isEmpty()) {
        raiseExceptionToUi(new IllegalStateException(newMsg), "Dispense Warning");
        viewModel.warningMessageProperty().set("");
      }
    });
    viewModel.stateProperty().addListener((obs, oldState, newState) -> {
      if (newState == State.ACTIVE) {
        switchPowerButton.setText("switch OFF");
      } else if (newState == State.INACTIVE) {
        switchPowerButton.setText("switch ON");
      }
      switchPowerButton.setDisable(false);
    });
    if (viewModel.stateProperty().get() == State.ACTIVE) {
      switchPowerButton.setText("switch OFF");
    } else {
      switchPowerButton.setText("switch ON");
    }
    dailyFeedingTable.disableProperty().bind(dailyFeedingRadioButton.selectedProperty().not());
    intervalFeedingTable.disableProperty()
        .bind(intervalFeedingRadioButton.selectedProperty().not());
    viewModel.setDailyFeedingEnabledProperty(dailyFeedingRadioButton.selectedProperty());
    viewModel.setIntervalFeedingEnabledProperty(intervalFeedingRadioButton.selectedProperty());
  }

  /**
   * Constructor.
   */
  public PetFeederController(PetFeederViewModel viewModel, Runnable onDeleteCallback) {
    logger.info("Creating PetFeederController for {}", viewModel);
    this.viewModel = viewModel;
    this.onDeleteCallback = onDeleteCallback;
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
  }

  private void raiseExceptionToUi(final Exception e, final String header) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle("Error");
    alert.setHeaderText(header);
    alert.setContentText(e.getMessage());
    alert.showAndWait();
  }

  @FXML
  public void switchOn(ActionEvent event) {
    try {
      viewModel.switchOn();
    } catch (IllegalParameterException | IllegalStateException e) {
      raiseExceptionToUi(e, "Error while switching on the pet feeder");
    }
  }

  @FXML
  public void switchOff(ActionEvent event) {
    try {
      viewModel.switchOff();
    } catch (IllegalParameterException | IllegalStateException e) {
      raiseExceptionToUi(e, "Error while switching off the pet feeder");
    }
  }

  @FXML
  public void clean(ActionEvent event) {
    try {
      if (!stateLabel.textProperty().get().equals("ACTIVE")) {
        throw new IllegalStateException("Feeder must be ACTIVE to clean");
      }
      viewModel.clean();
    } catch (IllegalParameterException | IllegalStateException e) {
      raiseExceptionToUi(e, "Error while cleaning the pet feeder");
    }
  }

  @FXML
  public void dispenseNow(ActionEvent event) {
    try {
      if (!stateLabel.textProperty().get().equals("ACTIVE")) {
        throw new IllegalStateException("Feeder is not active");
      }

      int amount = dispenseAmountSpinner.getValue();  // holt Menge aus Spinner
      viewModel.dispenseFood(amount);

    } catch (IllegalParameterException | IllegalStateException e) {
      raiseExceptionToUi(e, "Error while dispensing food");
    }
  }



  @FXML
  public void dailyFeedingSelected(ActionEvent event) {
    intervalFeedingStartTextField.setDisable(true);
    intervalFeedingEndTextField.setDisable(true);
    intervalFeedingIntervalTextField.setDisable(true);
    intervalFeedingButton.setDisable(true);
    intervalFeedingIntervalTextFieldLabel.setTextFill(Color.GRAY);
    dailyFeedingTimeTextField.setDisable(false);
    dailyFeedingTimeButton.setDisable(false);
  }

  @FXML
  public void intervalFeedingSelected(ActionEvent event) {
    dailyFeedingTimeTextField.setDisable(true);
    dailyFeedingTimeButton.setDisable(true);
    intervalFeedingStartTextField.setDisable(false);
    intervalFeedingEndTextField.setDisable(false);
    intervalFeedingIntervalTextField.setDisable(false);
    intervalFeedingButton.setDisable(false);
    intervalFeedingIntervalTextFieldLabel.setTextFill(Color.BLACK);
  }

  @FXML
  public void addNewDailyFeeding(ActionEvent event) {
    String time = dailyFeedingTimeTextField.getText();
    if (time.isEmpty() || !time.matches("\\d{2}:\\d{2}")) {
      raiseExceptionToUi(
          new IllegalParameterException("Please enter the time in the format of hh:mm"),
          "Input error");
      return;
    }
    boolean exists = viewModel.dailyFeedingsProperty().stream()
        .anyMatch(f -> f.timeProperty().get().equals(time));
    if (exists) {
      raiseExceptionToUi(
          new IllegalParameterException("This time is already scheduled for daily feeding."),
          "Duplicate Entry");
      return;
    }
    try {
      String[] parts = time.split(":");
      int hour = Integer.parseInt(parts[0]);
      int minute = Integer.parseInt(parts[1]);
      if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
        raiseExceptionToUi(new IllegalParameterException("Time must be between 00:00 and 23:59"),
            "Input error");
        return;
      }
    } catch (NumberFormatException e) {
      raiseExceptionToUi(new IllegalParameterException("Invalid time format"), "Input error");
      return;
    }
    viewModel.dailyFeedingsProperty().add(new DailyFeeding(time, "\uD83D\uDD34"));
    viewModel.scheduleDailyFeeding(time);
    dailyFeedingTable.sort();
    dailyFeedingTimeTextField.clear();
  }

  @FXML
  public void addNewIntervalFeeding(ActionEvent event) {
    String start = intervalFeedingStartTextField.getText();
    String end = intervalFeedingEndTextField.getText();
    String interval = intervalFeedingIntervalTextField.getText();

    if (start.isEmpty() || !start.matches("\\d{2}:\\d{2}") ||
        end.isEmpty() || !end.matches("\\d{2}:\\d{2}") ||
        interval.isEmpty() || !interval.matches("\\d+")) {
      raiseExceptionToUi(new IllegalParameterException(
              "Please enter the time in the format of hh:mm and the intervals as a number"),
          "Input error");
      return;
    }

    String finalStart = start;
    String finalEnd = end;

    try {
      LocalTime startTime = LocalTime.parse(start);
      LocalTime endTime = LocalTime.parse(end);

      if (startTime.isAfter(endTime)) {
        LocalTime temp = startTime;
        startTime = endTime;
        endTime = temp;
        start = startTime.toString();
        end = endTime.toString();
        intervalFeedingStartTextField.setText(start);
        intervalFeedingEndTextField.setText(end);
      }

      boolean exists = viewModel.intervalFeedingsProperty().stream()
          .anyMatch(f -> f.startProperty().get().equals(finalStart)
              && f.endProperty().get().equals(finalEnd));

      if (exists) {
        raiseExceptionToUi(new IllegalParameterException(
            "This intervals (start and end) is already scheduled."), "Duplicate Entry");
        return;
      }

      long intervalMinutes = Long.parseLong(interval);

      if (startTime.plusMinutes(intervalMinutes).isAfter(endTime)) {
        raiseExceptionToUi(new IllegalParameterException(
            "Interval is too large for the selected time window."), "Invalid Interval");
        return;
      }

      int feedingsCount = 0;
      LocalTime t = startTime.plusMinutes(intervalMinutes);
      while (!t.isAfter(endTime)) {
        feedingsCount++;
        t = t.plusMinutes(intervalMinutes);
      }

      if (feedingsCount == 0) {
        raiseExceptionToUi(new IllegalParameterException(
            "No feedings fit within the selected time range."), "Invalid Interval");
        return;
      }

      StringBuilder initialSquares = new StringBuilder();
      for (int i = 0; i < feedingsCount; i++) {
        initialSquares.append("\uD83D\uDD34");  // rot
        if (i < feedingsCount - 1) {
          initialSquares.append(" ");
        }
      }

      IntervalFeeding feeding =
          new IntervalFeeding(start, end, interval, initialSquares.toString());
      viewModel.intervalFeedingsProperty().add(feeding);
      viewModel.scheduleIntervalFeeding(start, end, interval);

      intervalFeedingTable.sort();
      intervalFeedingStartTextField.clear();
      intervalFeedingEndTextField.clear();
      intervalFeedingIntervalTextField.clear();
    } catch (Exception e) {
      raiseExceptionToUi(new IllegalParameterException("Invalid time or intervals format"),
          "Input error");
    }
  }

  private void adjustIntervalFoodDispensedColumnWidth() {
    double maxWidth = 0;
    Font font = Font.font("System", 12);
    for (IntervalFeeding feeding : intervalFeedingTable.getItems()) {
      String text = feeding.foodDispensedProperty().get();
      Text helper = new Text(text);
      helper.setFont(font);
      maxWidth = Math.max(maxWidth, helper.getLayoutBounds().getWidth());
    }
    maxWidth += 32;
    intervalFoodDispensedColumn.setPrefWidth(maxWidth);
  }

  @FXML
  public void openDeleteWindow(ActionEvent event) {
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Delete Feeder");
    alert.setHeaderText("Are you sure you want to delete " + viewModel.nameProperty().get() + "?");

    ButtonType confirmButton = new ButtonType("Proceed", ButtonBar.ButtonData.OK_DONE);
    ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
    alert.getButtonTypes().setAll(confirmButton, cancelButton);

    alert.showAndWait().ifPresent(response -> {
      if (response == confirmButton) {
        deleteFeeder(event);
      }
    });
  }

  @FXML
  public void deleteFeeder(ActionEvent event) {
    try {
      viewModel.deleteFeeder();
      if (onDeleteCallback != null) {
        onDeleteCallback.run();
      }
    } catch (IllegalParameterException e) {
      raiseExceptionToUi(e, "Error while deleting the pet feeder");
    }
  }

  @FXML
  public void refillFood(ActionEvent event) {
    if (!stateLabel.textProperty().get().equals("INACTIVE")) {
      raiseExceptionToUi(
          new IllegalStateException("Pet feeder must be in INACTIVE state to refill food"),
          "Refill Error");
      return;
    }
    viewModel.refillFoodToMax();  // korrekt über ViewModel
  }


  @FXML
  public void switchPower(ActionEvent event) {
    switchPowerButton.setDisable(true);
    try {
      if (viewModel.stateProperty().get() == State.ACTIVE) {
        viewModel.switchOff();
      } else if (viewModel.stateProperty().get() == State.INACTIVE) {
        viewModel.switchOn();
      }
    } catch (IllegalParameterException | IllegalStateException e) {
      raiseExceptionToUi(e, "Error while switching power");
      switchPowerButton.setDisable(false);
    }
  }

  @FXML
  public void editFeeder(ActionEvent event) {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/petfeeder/EditFeederScreen.fxml"));
      editFeederScreenController editScreen = new editFeederScreenController();
      loader.setRoot(editScreen);
      loader.setController(editScreen);
      loader.load();
      editScreen.setViewModel(viewModel);
      Stage stage = new Stage();
      editScreen.setDialogStage(stage);
      stage.setTitle("edit Feeder " + viewModel.nameProperty().get());
      stage.setScene(new Scene(editScreen));
      stage.initModality(Modality.APPLICATION_MODAL);
      stage.showAndWait();
    } catch (IOException e) {
      raiseExceptionToUi(e, "Failed to open Edit Feeder Screen");
    }
  }
}
