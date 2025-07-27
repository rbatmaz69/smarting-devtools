package de.hhn.it.devtools.javafx.petfeeder.view;

import de.hhn.it.devtools.apis.petfeederservice.FoodType;
import de.hhn.it.devtools.javafx.petfeeder.viewmodel.PetFeederViewModel;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class editFeederScreenController extends GridPane {

    @FXML
    private TextField nameTextField;
    @FXML
    private TextField locationTextField;
    @FXML
    private ComboBox<FoodType> foodTypeComboBox;
    @FXML
    private Spinner<Integer> dispenseAmountSpinner;
    @FXML
    private Button saveChanges;

    private PetFeederViewModel viewModel;
    private Stage dialogStage;

    public void setViewModel(PetFeederViewModel viewModel) {
        this.viewModel = viewModel;
        nameTextField.setText(viewModel.nameProperty().get());
        locationTextField.setText(viewModel.locationProperty().get());
        foodTypeComboBox.getItems().setAll(FoodType.values());
        foodTypeComboBox.setValue(viewModel.foodTypeProperty().get());
        dispenseAmountSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(10, 100,
                        viewModel.scheduledFeedAmountProperty().get(), 10)
        );
        nameTextField.setPromptText(viewModel.nameProperty().get());
        locationTextField.setPromptText(viewModel.locationProperty().get());
        foodTypeComboBox.setPromptText(viewModel.foodTypeProperty().get() != null ?
                viewModel.foodTypeProperty().get().toString() : "");
        dispenseAmountSpinner.getEditor().setPromptText(
                String.valueOf(viewModel.scheduledFeedAmountProperty().get()));
    }

    public void setDialogStage(Stage stage) {
        this.dialogStage = stage;
    }

    @FXML
    private void initialize() {
        foodTypeComboBox.setItems(FXCollections.observableArrayList(FoodType.values()));
        dispenseAmountSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(10, 500, 10, 10)
        );
    }

    @FXML
    private void saveChanges() {
        viewModel.nameProperty().set(nameTextField.getText());
        viewModel.locationProperty().set(locationTextField.getText());
        viewModel.foodTypeProperty().set(foodTypeComboBox.getValue());
        viewModel.scheduledFeedAmountProperty().set(dispenseAmountSpinner.getValue());
        if (dialogStage != null) {
            dialogStage.close();
        }
    }
}