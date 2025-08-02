package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.IdealCondition;
import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareInstruction;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import de.hhn.it.devtools.apis.plantcare.PlantCondition;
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
import java.util.Set;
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

    ManagedPlant(Sensor moisture, Sensor temperature) {
      this.moistureSensor = (MoistureSensor) Objects.requireNonNull(moisture);
      this.temperatureSensor = (TemperatureSensor) Objects.requireNonNull(temperature);
      this.lastWatered = LocalDateTime.now();
      this.customInstructions = null;
    }
  }

  private final Map<Plant, ManagedPlant> managedPlants = new HashMap<>();
  private final SensorHistoryManager historyManager = new SensorHistoryManager();
  private final ScenarioController scenarioController;

  public PlantCareServiceImpl(ScenarioController scenarioController) {
    this.scenarioController = Objects.requireNonNull(scenarioController);
  }

  public PlantCareServiceImpl() {
    this(new ScenarioController());
  }

  @Override
  public void registerPlant(Plant plant, Sensor moisture, Sensor temperature) {
    Objects.requireNonNull(plant, "Plant must not be null.");
    managedPlants.put(plant, new ManagedPlant(moisture, temperature));
    log.debug("Registered plant {}", plant);
  }

  @Override
  public PlantCondition getCurrentCondition(Plant plant) {
    ManagedPlant mp = getManagedPlantOrThrow(plant);
    double currentMoisture = mp.moistureSensor.getCurrentMoisture();
    double currentTemp = mp.temperatureSensor.getCurrentTemperature();
    return new PlantCondition(currentTemp, currentMoisture);
  }

  @Override
  public boolean isHealthy(PlantCondition current, IdealCondition ideal) {
    return ideal.isWithinIdeal(current);
  }

  @Override
  public List<String> getWarnings(PlantCondition current, IdealCondition ideal) {
    List<String> warnings = new ArrayList<>();
    if (current.temperature() < ideal.minTemperature()) {
      warnings.add("Temperature is too low.");
    } else if (current.temperature() > ideal.maxTemperature()) {
      warnings.add("Temperature is too high.");
    }
    if (current.moisture() < ideal.idealMoisture() - 10) {
      warnings.add("Soil moisture is too low.");
    } else if (current.moisture() > ideal.idealMoisture() + 10) {
      warnings.add("Soil moisture is too high.");
    }
    return warnings;
  }

  @Override
  public List<String> getCareTips(Plant plant) {
    ManagedPlant managedPlant = getManagedPlantOrThrow(plant);
    PlantCondition current = getCurrentCondition(plant);
    IdealCondition ideal = parseIdealCondition(plant.getSpecies());
    List<String> warnings = getWarnings(current, ideal);
    List<String> tips = new ArrayList<>();

    for (String warning : warnings) {
      switch (warning) {
        case "Soil moisture is too low.":
          tips.add("Water the plant.");
          break;
        case "Soil moisture is too high.":
          tips.add("Soil is too moist. "
              + "Avoid overwatering.");
          break;
        case "Temperature is too low.":
          tips.add("Move the plant to a warmer location.");
          break;
        case "Temperature is too high.":
          tips.add("Move the plant to "
              + "a cooler location.");
          break;
        default:
          break;
      }
    }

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
  public void simulate() {
    for (Map.Entry<Plant, ManagedPlant> entry : managedPlants.entrySet()) {
      ManagedPlant mp = entry.getValue();
      scenarioController.applyScenario(mp.moistureSensor);
      scenarioController.applyScenario(mp.temperatureSensor);

      double newMoisture = mp.moistureSensor.generateData();
      entry.getKey().setMoistureLevel(newMoisture);
      historyManager.recordMoisture(entry.getKey(), newMoisture);

      mp.temperatureSensor.generateData();
    }
  }

  @Override
  public void waterPlant(Plant plant) {
    ManagedPlant mp = getManagedPlantOrThrow(plant);
    double idealMoisture = plant.getSpecies().getIdealMoisture();
    mp.moistureSensor.water(idealMoisture);
    plant.setMoistureLevel(mp.moistureSensor.getCurrentMoisture());
    mp.lastWatered = LocalDateTime.now();
    log.info("Plant " + plant.getName() + " was watered");
  }

  @Override
  public void waterPlantTo(Plant plant, Integer value){
    ManagedPlant mp = getManagedPlantOrThrow(plant);
    mp.moistureSensor.water(value);
    plant.setMoistureLevel(mp.moistureSensor.getCurrentMoisture());
    mp.lastWatered = LocalDateTime.now();
    log.info("Plant " + plant.getName() + " was watered to " + value);
  }

  @Override
  public void removePlant(Plant plant) {
    managedPlants.remove(plant);
    log.debug("Plant " + plant.getName() + " removed");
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

  @Override
  public void update() {
    simulate();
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
        sp.getMinIdealTemperature(),
        sp.getMaxIdealTemperature(),
        sp.getIdealMoisture()
    );
  }

  @Override
  public String getCustomCareInstructions(Plant plant) {
    return plant.getCustomInstructions();
  }
}
