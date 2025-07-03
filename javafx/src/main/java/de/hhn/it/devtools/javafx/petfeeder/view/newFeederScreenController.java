package de.hhn.it.devtools.javafx.petfeeder.view;

import de.hhn.it.devtools.apis.petfeederservice.*;
import de.hhn.it.devtools.javafx.petfeeder.viewmodel.PetFeederViewModel;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;


import java.net.URL;
import java.util.ResourceBundle;

public class newFeederScreenController extends GridPane implements Initializable {
    private static final org.slf4j.Logger logger =
            org.slf4j.LoggerFactory.getLogger(PetFeederController.class);
    private final AdminPetFeederService service;
    private final Runnable refreshFeederList;

    @FXML
    private TextField nameTextField;
    @FXML
    private TextField locationTextField;
    @FXML
    private ComboBox<FoodType> foodTypeComboBox;
    @FXML
    private Spinner<Integer> dispenseAmountSpinner;


    @FXML
    public void initialize(URL location, ResourceBundle resources) {
        foodTypeComboBox.setItems(FXCollections.observableArrayList(FoodType.values()));
        dispenseAmountSpinner.setValueFactory(
            new SpinnerValueFactory.IntegerSpinnerValueFactory(10, 500, 10, 10)
        );

    }

    public newFeederScreenController(AdminPetFeederService service, Runnable refreshFeederList) {
        this.service = service;
        this.refreshFeederList = refreshFeederList;
    }

    @FXML
    public void addNewFeeder() {
        String name = nameTextField.getText();
        String location = locationTextField.getText();
        FoodType foodType = foodTypeComboBox.getValue();

        if (name.isEmpty() || location.isEmpty() || foodType == null) {
            raiseExceptionToUi(
                    new IllegalArgumentException("All fields must be filled out"),
                    "Invalid Input"
            );
        } else {
            try {
                PetFeederConfiguration config = new PetFeederConfiguration(location, name);
                service.addPetFeeder(config);
                PetFeederViewModel viewModel = new PetFeederViewModel(config, (PetFeederService) service);
                viewModel.foodTypeProperty().set(foodType);
                if (refreshFeederList != null) {
                    refreshFeederList.run();
                }
                nameTextField.getScene().getWindow().hide();
            } catch (de.hhn.it.devtools.apis.exceptions.IllegalParameterException e) {
                raiseExceptionToUi(e, "Failed to add new feeder");
            }
        }
        nameTextField.clear();
        locationTextField.clear();
        foodTypeComboBox.setValue(null);
    }

    private void raiseExceptionToUi(final Exception e, final String header) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(header);
        alert.setContentText(e.getMessage());
        alert.showAndWait();
    }
}