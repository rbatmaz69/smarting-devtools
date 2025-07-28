package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.util.List;

public class ConditionWarningPopupHelper {

    public static void showWarnings(List<Plant> plants, PlantCareService plantCareService) {
        for (Plant plant : plants) {
            PlantCondition current = plantCareService.getCurrentCondition(plant);
            PlantSpecies species = plant.getSpecies();

            IdealCondition ideal = new IdealCondition(
                    species.getMaxIdealTemperature(),
                    species.getMinIdealTemperature(),
                    species.getIdealMoisture()
            );

            if (!ideal.isWithinIdeal(current)) {
                String message = getScenarioMessage(current, ideal);
                if (message != null) {
                    String title = "⚠ " + plant.getName() + " Alert";
                    Platform.runLater(() -> {
                        Alert alert = new Alert(Alert.AlertType.WARNING);
                        alert.setTitle(title);
                        alert.setHeaderText(null);
                        alert.setContentText(message);
                        alert.show();
                    });
                }
            }
        }
    }

    private static String getScenarioMessage(PlantCondition c, IdealCondition ideal) {
        double temp = c.temperature();
        double moisture = c.moisture();

        double minTemperature = ideal.minTemperature();
        double maxTemperature = ideal.maxTemperature();
        double idealMoisture = ideal.idealMoisture();

        // Desert of Doom
        if (temp >= maxTemperature && moisture <= (idealMoisture - 15.0)) {
            return "Cactus Mode Activated – Water your plant before it revolts!";
        }

//        // Mild & Manageable
//        if (temp >= 20 && temp <= 25 && Math.abs(moisture - 50) <= 10) {
//            return "Finally, Emma! This is the life.";
//        }

        // Tsunami Tuesday
        if (moisture >= (idealMoisture + 15.0)) {
            return "You’re drowning me! Not all plants are water lilies!";
        }

//        // Great Indoor Tornado
//        if (temp <= 10 && moisture < 40) {
//            return "ARE YOU TRYING TO TURN ME INTO A FROZEN SALAD?!";
//        }
//
//        // Midnight Melodrama
//        if (temp <= 15 && moisture > 40 && moisture < 80) {
//            return "Shh… Let me sleep, human.";
//        }

        // Critical alert for moisture approaching 0
        if (moisture <= 1.0 && idealMoisture != 0.0) {
            return "CRITICAL! Your plant is about to be dryer than a desert!";
        }

        // Critical alert for moisture approaching 100
        if (moisture >= 99.0 && idealMoisture != 100.0) {
            return "CRITICAL! Did you plant your plant in the ocean?";
        }

        // Critical alert for temperature dropping below -60°
        if (temp <= -60.0 && maxTemperature <= -60.0) {
            return "CRITICAL! Your plant is about to experience the ice age!";
        }

        return null;
    }
}