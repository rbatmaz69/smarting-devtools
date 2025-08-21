package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.DemoControlFacade;
import de.hhn.it.devtools.apis.plantcare.Plant;
import de.hhn.it.devtools.apis.plantcare.PlantCareService;
import de.hhn.it.devtools.apis.plantcare.PlantCondition;
import de.hhn.it.devtools.apis.plantcare.Sensor;
import de.hhn.it.devtools.apis.plantcare.Weather;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Concrete implementation of the DemoControlFacade interface.
 * This class simulates the passage of time and environmental changes based on weather.
 * It holds the global state of the environment.
 */
public class DemoControlFacadeImpl implements DemoControlFacade {

  private static final class Sensors {
    final Sensor moisture;
    final Sensor temperature;

    Sensors(Sensor m, Sensor t) {
      this.moisture = m;
      this.temperature = t;
    }
  }

  private final PlantCareService plantCareService;
  private double environmentTemperature;
  private double environmentMoisture;
  private int simulatedHour;
  private Weather currentWeather;
  private String currentDay;
  private String currentTimeOfDay;
  private final Map<String, Double> plantMoistureLevels = new HashMap<>();
  private final Map<Plant, Sensors> sensorsByPlant = new HashMap<>();

  /**
   * Creates a new instance of the environment controller.
   * The simulation starts at hour 0 with CLOUDED weather and ideal sensor values.
   * Doesn't take a plantCareService and can't handle simulation ticks.
   */
  @Deprecated
  public DemoControlFacadeImpl() {
    this.plantCareService = null;
    reset();
  }

  /**
   * Creates a new instance of the environment controller with service.
   */
  public DemoControlFacadeImpl(PlantCareService plantCareService) {
    this.plantCareService = Objects.requireNonNull(plantCareService);
    reset();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void skipHours(int hours) {
    if (hours == 0) {
      return;
    }
    simulatedHour = (simulatedHour + hours) % 24;
    if (simulatedHour < 0) {
      simulatedHour += 24;
    }

    // Update environment based on the current weather over time
    updateEnvironment(hours, this.currentWeather);
  }

  /**
   * Updates the global environment variables based on weather over a given duration.
   *
   * @param hours   The number of hours that have passed.
   * @param weather The current weather condition during this time.
   */
  private void updateEnvironment(int hours, Weather weather) {
    double tempChangeFactor = 0;
    double moistureChangeFactor = 0;

    switch (weather) {
      case SUN:
        tempChangeFactor = 1.5;
        moistureChangeFactor = -3.0;
        break;
      case CLOUDED:
        tempChangeFactor = 0.3;
        moistureChangeFactor = -0.5;
        break;
      case FOG:
        tempChangeFactor = -0.2;
        moistureChangeFactor = 0.2;
        break;
      case WIND:
        tempChangeFactor = -0.5;
        moistureChangeFactor = -2.0;
        break;
      case RAIN:
        tempChangeFactor = -1.0;
        moistureChangeFactor = 10.0;
        break;
      case SNOW:
        tempChangeFactor = -3.0;
        moistureChangeFactor = -0.1;
        break;
      default:
        break;
    }

    environmentTemperature += tempChangeFactor * hours;
    environmentMoisture += moistureChangeFactor * hours;

    // Clamp values to a realistic range
    environmentTemperature = Math.max(-10.0, Math.min(40.0, environmentTemperature));
    environmentMoisture = Math.max(0.0, Math.min(100.0, environmentMoisture));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final void reset() {
    simulatedHour = 0;
    currentWeather = Weather.CLOUDED;
    environmentTemperature = 22.0;
    environmentMoisture = 65.0;
    sensorsByPlant.clear();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void setWeather(Weather weather) {
    this.currentWeather = weather;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void water() {
    this.environmentMoisture += 30.0;
    if (this.environmentMoisture > 100.0) {
      this.environmentMoisture = 100.0;
    }
  }

  @Override
  public int getCurrentHour() {
    return simulatedHour;
  }

  @Override
  public Weather getCurrentWeather() {
    return currentWeather;
  }

  @Override
  public double getCurrentTemperature() {
    return Math.round(environmentTemperature * 10.0) / 10.0;
  }

  @Override
  public double getCurrentMoisture() {
    if (!plantMoistureLevels.isEmpty()) {
      return Math.round(
          plantMoistureLevels.values().stream()
              .mapToDouble(Double::doubleValue)
              .average()
              .orElse(environmentMoisture)
              * 10.0)
          / 10.0;
    }
    return Math.round(environmentMoisture * 10.0) / 10.0;
  }

  @Override
  public void setDay(String day) {
    this.currentDay = day;
  }

  @Override
  public void setTimeOfDay(String timeOfDay) {
    this.currentTimeOfDay = timeOfDay;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void waterSpecific(String plantName) {
    double current = plantMoistureLevels.getOrDefault(plantName, environmentMoisture);
    current += 20.0;
    if (current > 100.0) {
      current = 100.0;
    }
    plantMoistureLevels.put(plantName, current);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void simulate() {
    if (plantCareService == null) {
      return;
    }

    for (Map.Entry<Plant, Sensors> e : sensorsByPlant.entrySet()) {
      Plant plant = e.getKey();
      Sensors s = e.getValue();

      double newMoisture = s.moisture.generateData();
      double newTemp = s.temperature.generateData();

      plantCareService.updateCondition(
          plant, new PlantCondition(newTemp, newMoisture)
      );
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void registerPlant(Plant plant, Sensor moisture, Sensor temperature) {
    sensorsByPlant.put(plant, new Sensors(moisture, temperature));
    if (plantCareService != null) {
      plantCareService.registerPlant(plant, moisture, temperature);
    }
  }
}
