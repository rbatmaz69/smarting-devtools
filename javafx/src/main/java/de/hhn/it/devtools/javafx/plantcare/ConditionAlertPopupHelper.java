package de.hhn.it.devtools.javafx.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantAlertListener;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handles the display of alerts for plants in the UI.
 * Implements the PlantAlertListener to receive alert updates and
 * shows pop-up alerts with throttling to avoid excessive notifications.
 */
public class ConditionAlertPopupHelper implements PlantAlertListener {

  private static final long ALERT_COOLDOWN_MS = 15000;
  private static final Logger log = LoggerFactory.getLogger(ConditionAlertPopupHelper.class);

  /**
   * Holds the last warning messages and the timestamp of when they were shown.
   */
  private record AlertRecord(List<String> warnings, long timestamp) {
  }

  /**
   * Keeps track of the last shown alerts for each plant using the plant's name as a key.
   */
  private final Map<String, AlertRecord> lastAlerts = new HashMap<>();

  /**
   * This method is called by the PlantCareService whenever a plant's condition
   * might have triggered an alert.
   *
   * @param plant    the plant that is affected
   * @param warnings the list of generated alert messages for the plant
   */
  @Override
  public void onAlert(Plant plant, List<String> warnings) {
    String plantId = plant.getName();
    long now = System.currentTimeMillis();

    AlertRecord previous = lastAlerts.get(plantId);

    if (previous == null) {
      if (!warnings.isEmpty()) {
        lastAlerts.put(plantId, new AlertRecord(warnings, now));
        log.info("Displaying alert for plant '{}': {}", plant.getName(), warnings);
        showPopup(plant, warnings);
      }
    }

    boolean hasNewContent;
    boolean cooldownElapsed;

    if (previous != null) {
      hasNewContent = !previous.warnings().equals(warnings);
      cooldownElapsed = (now - previous.timestamp()) > ALERT_COOLDOWN_MS;
    } else {
      hasNewContent = false;
      cooldownElapsed = false;
    }

    if (hasNewContent || cooldownElapsed) {
      lastAlerts.put(plantId, new AlertRecord(warnings, now));

      if (!warnings.isEmpty()) {
        showPopup(plant, warnings);
        log.info("Displaying alert for plant '{}': {}", plant.getName(), warnings);
      } else {
        log.debug(
            "Alert for plant '{}' suppressed. Reason: state unchanged and cooldown not elapsed.",
            plant.getName());
      }
    }
  }

  /**
   * Helper method to display the alert pop-up on the JavaFX Application Thread.
   *
   * @param plant    The plant the alert is for.
   * @param warnings The messages to display.
   */
  private void showPopup(Plant plant, List<String> warnings) {
    Platform.runLater(() -> {
      Alert alert = new Alert(Alert.AlertType.WARNING);
      alert.setTitle("⚠ " + plant.getName() + " Alert");
      alert.setHeaderText("Alert for " + plant.getName());

      alert.setContentText(String.join("\n", warnings));

      alert.show();
    });
  }
}