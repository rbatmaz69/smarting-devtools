package de.hhn.it.devtools.apis.plantcare;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * The PlantCareService provides an API to manage plants, simulate environmental changes,
 * and retrieve information and warnings about the plants.
 */
public interface PlantCareService {

  /**
   * Registers a plant for monitoring.
   *
   * @param plant       the plant to monitor
   * @param moisture    configuration for the moisture sensor
   * @param temperature configuration for the temperature sensor
   */
  void registerPlant(Plant plant, Sensor moisture, Sensor temperature);

  /**
   * Returns the simulated sensor data for a plant.
   *
   * @param plant the requested plant
   * @return the current condition of the plant
   */
  PlantCondition getCurrentCondition(Plant plant);

  /**
   * Checks whether the condition falls within the ideal ranges.
   *
   * @param current the current sensor data
   * @param ideal   the ideal environmental conditions
   * @return true if the plant is healthy; false otherwise
   */
  boolean isHealthy(PlantCondition current, IdealCondition ideal);

  /**
   * Generates a list of care tips/warnings for a plant.
   *
   * @param current the current condition
   * @param ideal   the ideal condition range
   * @return a list of CareWarningType enums representing the issues
   */
  List<CareWarningType> getWarnings(PlantCondition current, IdealCondition ideal);

  /**
   * Simple alternative to generate a list of care tips.
   * Takes a plant instead of ideal values to be used in the UI layer.
   *
   * @param plant the plant to check
   * @return a list of CareWarningType enums representing the issues
   */
  List<CareWarningType> getWarnings(Plant plant);

  /**
   * Returns a list of care tips for a specific plant.
   *
   * @param plant the requested plant
   * @return a list of plant care tips
   */
  List<String> getCareTips(Plant plant);

  /**
   * Simulates the passing of one hour.
   */
  void simulate();

  /**
   * Simulates watering a plant to its ideal value.
   *
   * @param plant Plant to be watered.
   */
  void waterPlant(Plant plant);

  /**
   * Simulates watering a plant to a fixed amount.
   *
   * @param plant Plant to be watered.
   * @param value Amount to be watered to.
   */
  void waterPlantTo(Plant plant, Integer value);

  /**
   * Removes a plant from monitoring.
   *
   * @param plant the plant to remove
   */
  void removePlant(Plant plant);

  /**
   * Updates the custom care instructions for a plant.
   *
   * @param plant        the plant to update
   * @param instructions the new care instructions text
   */
  void updateCareInstructions(Plant plant, String instructions);

  /**
   * Returns all registered plants.
   *
   * @return a set of all plants
   */
  Set<Plant> getAllPlants();

  /**
   * Alias for getAllPlants() to support legacy UI code.
   *
   * @return a set of all plants
   */
  default Set<Plant> getPlants() {
    return getAllPlants();
  }

  /**
   * General update/tick method for service.
   */
  void update();

  /**
   * Returns custom care instructions inputted by the user.
   *
   * @return custom care instructions.
   */
  String getCustomCareInstructions(Plant plant);

  /**
   * Registers a PlantWarningListener to be notified of warnings.
   * This is the new method to decouple UI updates from the simulation logic.
   *
   * @param listener the listener to register
   */
  void registerPlantWarningListener(PlantWarningListener listener);

//  List<String> generateAlertMessages(PlantCondition c, IdealCondition ideal);

  Optional<AlertType> generateAlertType(PlantCondition c, IdealCondition ideal);
}
