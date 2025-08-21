package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.CareWarningType;
import de.hhn.it.devtools.apis.plantcare.IdealCondition;
import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantAlertType;
import de.hhn.it.devtools.apis.plantcare.PlantCareInstruction;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import de.hhn.it.devtools.apis.plantcare.PlantCondition;
import de.hhn.it.devtools.apis.plantcare.PlantAlertListener;
import de.hhn.it.devtools.apis.plantcare.PlantSpecies;
import de.hhn.it.devtools.apis.plantcare.Sensor;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementation of the {@link PlantCareService} interface.
 * Manages plants and their associated sensors, and simulates their environment.
 */
public class PlantCareServiceImpl implements PlantCareService {
  private static final Logger log = LoggerFactory.getLogger(PlantCareServiceImpl.class);

  /**
   * Helper class that bundles sensors for a specific plant.
   */
  private static class ManagedPlant {
    final MoistureSensor moistureSensor;
    final TemperatureSensor temperatureSensor;
    LocalDateTime lastWatered;
    String customInstructions;

    PlantCondition lastReading;

    ManagedPlant(Sensor moisture, Sensor temperature) {
      this.moistureSensor = (MoistureSensor) Objects.requireNonNull(moisture);
      this.temperatureSensor = (TemperatureSensor) Objects.requireNonNull(temperature);
      this.lastWatered = LocalDateTime.now();
      this.customInstructions = null;
      this.lastReading = null;
    }
  }

  private final Map<Plant, ManagedPlant> managedPlants = new HashMap<>();
  private final SensorHistoryManager historyManager = new SensorHistoryManager();
  @Deprecated
  ScenarioController scenarioController;
  private final List<PlantAlertListener> alertListener = new ArrayList<>();
  private final Map<Plant, PlantAlertType> lastAlertStates = new HashMap<>();

  @Deprecated
  public PlantCareServiceImpl(ScenarioController scenarioController) {
    this.scenarioController = Objects.requireNonNull(scenarioController);
  }

  public PlantCareServiceImpl() {
  }

  @Override
  public void registerPlantAlertListener(PlantAlertListener listener) {
    alertListener.add(Objects.requireNonNull(listener));
    log.debug("Registered new PlantAlertListener: {}", listener.getClass().getSimpleName());
  }

  @Override
  public void registerPlant(Plant plant, Sensor moisture, Sensor temperature) {
    Objects.requireNonNull(plant, "Plant must not be null.");
    managedPlants.put(plant, new ManagedPlant(moisture, temperature));
    log.info("Registered plant {}", plant);
  }

  @Override
  public PlantCondition getCurrentCondition(Plant plant) {
    ManagedPlant mp = getManagedPlantOrThrow(plant);
    if (mp.lastReading != null) {
      return mp.lastReading;
    }

    double currentMoisture = mp.moistureSensor.getCurrentMoisture();
    double currentTemp = mp.temperatureSensor.getCurrentTemperature();
    return new PlantCondition(currentTemp, currentMoisture);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void updateCondition(Plant plant, PlantCondition reading) {
    ManagedPlant mp = getManagedPlantOrThrow(plant);

    mp.lastReading = reading;

    plant.setMoistureLevel(reading.moisture());
    historyManager.recordMoisture(plant, reading.moisture());

    IdealCondition ideal = parseIdealCondition(plant.getSpecies());
    Optional<PlantAlertType> newAlertTypeOpt = generateAlertType(reading, ideal);

    PlantAlertType newType = newAlertTypeOpt.orElse(null);
    PlantAlertType lastType = lastAlertStates.get(plant);

    if (newType != lastType) {
      if (newType == null) {
        lastAlertStates.remove(plant);
      } else {
        lastAlertStates.put(plant, newType);
      }
      List<String> messages = newAlertTypeOpt
          .map(t -> List.of(t.getMessage()))
          .orElse(List.of());
      for (PlantAlertListener l : alertListener) {
        l.onAlert(plant, messages);
        log.info(
            "Alert state for plant '{}' changed. Notifying listeners.",
            plant.getName()
        );
      }
    }
  }

  @Override
  public boolean isHealthy(PlantCondition current, IdealCondition ideal) {
    return ideal.isWithinIdeal(current);
  }

  /**
   * Generates a list of warning messages to give the user care instructions.
   *
   * @param current the current condition
   * @param ideal   the ideal condition range
   * @return a list of CareWarningTypes
   */
  @Override
  public List<CareWarningType> getWarnings(PlantCondition current, IdealCondition ideal) {
    List<CareWarningType> warnings = new ArrayList<>();

    if (current.temperature() < ideal.minTemperature()) {
      warnings.add(CareWarningType.TEMP_TOO_LOW);
    } else if (current.temperature() > ideal.maxTemperature()) {
      warnings.add(CareWarningType.TEMP_TOO_HIGH);
    }

    // Note: These are separate `if`s, not `else if`, because temperature and
    // moisture can be out of range simultaneously.
    if (current.moisture() < ideal.idealMoisture() - 10) {
      warnings.add(CareWarningType.MOISTURE_TOO_LOW);
    } else if (current.moisture() > ideal.idealMoisture() + 10) {
      warnings.add(CareWarningType.MOISTURE_TOO_HIGH);
    }

    return warnings;
  }

  /**
   * Simple alternative to generate a list of care tips.
   * Takes a plant instead of ideal values to be used in the UI layer.
   *
   * @param plant the plant to check
   * @return a list of CareWarningType enums representing the issues
   */
  @Override
  public List<CareWarningType> getWarnings(Plant plant) {
    PlantCondition current = getCurrentCondition(plant);
    IdealCondition ideal = parseIdealCondition(plant.getSpecies());

    return getWarnings(current, ideal);
  }

  /**
   * Generates a list of care tips for a plant based on its current condition.
   *
   * @param plant the plant to generate tips for
   * @return a list of care tips strings
   */
  @Override
  public List<String> getCareTips(Plant plant) {
    ManagedPlant managedPlant = getManagedPlantOrThrow(plant);
    PlantCondition current = getCurrentCondition(plant);
    IdealCondition ideal = parseIdealCondition(plant.getSpecies());

    List<CareWarningType> warningTypes = getWarnings(current, ideal);
    List<String> tips = warningTypes.stream()
        .map(CareWarningType::getCareTip)
        .collect(Collectors.toList());

    PlantCareInstruction instructions = plant.getSpecies().getCareInstruction();
    long wateringInterval = instructions.getWateringIntervalDays();
    long daysSinceLastWatering =
        ChronoUnit.DAYS.between(managedPlant.lastWatered, LocalDateTime.now());

    if (daysSinceLastWatering >= wateringInterval) {
      tips.add(String.format(
          "It's been %d days since the last watering "
              + "(recommended: %d days). Consider checking the moisture.",
          daysSinceLastWatering, wateringInterval
      ));
    }

    if (tips.isEmpty()) {
      tips.add("Everything is fine. No special care required.");
    }

    return tips;
  }

  @Override
  @Deprecated
  public void simulate() {
    log.debug("Simulation tick started for {} plants.", managedPlants.size());
    for (Map.Entry<Plant, ManagedPlant> entry : managedPlants.entrySet()) {
      Plant plant = entry.getKey();
      ManagedPlant mp = entry.getValue();

      scenarioController.applyScenario(mp.moistureSensor);
      scenarioController.applyScenario(mp.temperatureSensor);

      double newMoisture = mp.moistureSensor.generateData();
      entry.getKey().setMoistureLevel(newMoisture);
      historyManager.recordMoisture(entry.getKey(), newMoisture);

      mp.temperatureSensor.generateData();

      PlantCondition currentCondition = getCurrentCondition(plant);
      IdealCondition ideal = parseIdealCondition(plant.getSpecies());

      Optional<PlantAlertType> newAlertTypeOpt = generateAlertType(currentCondition, ideal);
      PlantAlertType newPlantAlertType = newAlertTypeOpt.orElse(null);

      PlantAlertType lastPlantAlertType = lastAlertStates.get(plant);

      if (newPlantAlertType != lastPlantAlertType) {
        if (newPlantAlertType == null) {
          lastAlertStates.remove(plant);
        } else {
          lastAlertStates.put(plant, newPlantAlertType);
        }

        List<String> messagesForListener = newAlertTypeOpt
            .map(plantAlertType -> List.of(plantAlertType.getMessage()))
            .orElse(Collections.emptyList());

        for (PlantAlertListener listener : alertListener) {
          listener.onAlert(plant, messagesForListener);
          log.info("Alert state for plant '{}' changed. Notifying listeners.", plant.getName());
        }
      }
    }
  }

  @Override
  public void waterPlant(Plant plant) {
    ManagedPlant mp = getManagedPlantOrThrow(plant);
    double idealMoisture = plant.getSpecies().getIdealMoisture();
    mp.moistureSensor.water(idealMoisture);
    mp.lastWatered = LocalDateTime.now();

    double temp;

    if (mp.lastReading != null) {
      temp = mp.lastReading.temperature();
    } else {
      temp = mp.temperatureSensor.getCurrentTemperature();
    }
    double moisture = mp.moistureSensor.getCurrentMoisture();

    updateCondition(plant, new PlantCondition(temp, moisture));
    log.info("Plant '{}' was watered. Moisture set to ideal value. ({}).", plant.getName(),
        idealMoisture);
  }

  @Override
  public void waterPlantTo(Plant plant, Integer value) {
    ManagedPlant mp = getManagedPlantOrThrow(plant);
    mp.moistureSensor.water(value);
    mp.lastWatered = LocalDateTime.now();

    double temp;

    if (mp.lastReading != null) {
      temp = mp.lastReading.temperature();
    } else {
      temp = mp.temperatureSensor.getCurrentTemperature();
    }
    double moisture = mp.moistureSensor.getCurrentMoisture();

    updateCondition(plant, new PlantCondition(temp, moisture));
    log.info("Plant '{}' was watered. Moisture set to {}.", plant.getName(),
        plant.getMoistureLevel());
  }

  @Override
  public void removePlant(Plant plant) {
    managedPlants.remove(plant);
    lastAlertStates.remove(plant);
    log.info("Plant removed: '{}'", plant.getName());
  }

  @Override
  public void updateCareInstructions(Plant plant, String instructions) {
    ManagedPlant mp = getManagedPlantOrThrow(plant);
    mp.customInstructions = instructions;
    plant.setCustomInstructions(mp.customInstructions);
  }

  @Override
  public Set<Plant> getAllPlants() {
    return Collections.unmodifiableSet(managedPlants.keySet());
  }

  /**
   * Alias for getAllPlants() to support legacy UI code.
   *
   * @return a set of all plants
   */
  @Override
  public Set<Plant> getPlants() {
    return PlantCareService.super.getPlants();
  }

  /**
   * Lookup a managed plant or throw if missing.
   */
  private ManagedPlant getManagedPlantOrThrow(Plant plant) {
    ManagedPlant mp = managedPlants.get(plant);
    if (mp == null) {
      throw new IllegalArgumentException("Plant not registered: " + plant.getName());
    }
    return mp;
  }

  /**
   * Parse ideal condition from species.
   */
  private IdealCondition parseIdealCondition(PlantSpecies sp) {
    return new IdealCondition(
        sp.getMaxIdealTemperature(),
        sp.getMinIdealTemperature(),
        sp.getIdealMoisture()
    );
  }

  @Override
  public String getCustomCareInstructions(Plant plant) {
    return plant.getCustomInstructions();
  }

  /**
   * Determines the current PlantAlertType based on plant conditions.
   * Returns an optional that remains empty if condition isn't critical
   *
   * @return Optional that contains an PlantAlertType or null
   */
  public Optional<PlantAlertType> generateAlertType(PlantCondition c, IdealCondition ideal) {
    double temp = c.temperature();
    double moisture = c.moisture();
    double minTemperature = ideal.minTemperature();
    double maxTemperature = ideal.maxTemperature();
    double idealMoisture = ideal.idealMoisture();

    if (moisture <= 2.0 && !(idealMoisture <= 2.0)) {
      return Optional.of(PlantAlertType.TOO_DRY);
    } else if (moisture >= 98.0 && !(idealMoisture >= 99.0)) {
      return Optional.of(PlantAlertType.DROWNING);
    } else if (temp <= -60.0 && minTemperature <= -60.0) {
      return Optional.of(PlantAlertType.ICE_AGE);
    } else if (temp >= maxTemperature && moisture <= (idealMoisture - 15.0)) {
      return Optional.of(PlantAlertType.CACTUS_MODE);
    } else if (moisture >= (idealMoisture + 15.0)) {
      return Optional.of(PlantAlertType.TSUNAMI_TUESDAY);
    }

    return Optional.empty();
  }
}
