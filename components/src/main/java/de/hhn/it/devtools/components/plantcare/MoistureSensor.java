package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.Sensor;
import java.time.LocalDateTime;
import java.util.Random;

/**
 * MoistureSensor simulates a soil moisture sensor that provides an hourly
 * reading between 0% (completely dry) and 100% (saturated).
 * Each invocation of generateData() represents one hour in the simulation.
 *
 * <ul>
 *    The moisture level decreases according to a configurable base evaporation rate
 *    plus a time-of-day dependent component
 *    (sinusoidal: greatest water loss at midday, least at night).
 *    To make the readings more realistic, a small random noise component is added.
 *    The constructor allows adjusting initial moisture, base evaporation, daily amplitude,
 *    noise magnitude, and random source for various scenarios.
 * </ul>
 *
 * <p>For our use case: simple default constructor.
 */
public class MoistureSensor implements Sensor {

  private final double baseDrop;
  private final double dailyAmplitude;
  private final double maxNoise;
  private final double minValue;
  private final Random random = new Random();

  private double currentMoisture;
  private int currentHour;
  private LocalDateTime lastTimestamp;

  /**
   * Creates a MoistureSensor with custom parameters.
   *
   * @param initial   initial moisture percentage (0–100)
   * @param baseDrop  base evaporation rate per hour in percentage
   * @param amplitude daily amplitude of evaporation (sinusoidal component) in percentage
   * @param noise     maximum noise level added to readings in percentage
   */
  public MoistureSensor(double initial, double baseDrop, double amplitude, double noise) {
    this.currentMoisture = initial;
    this.baseDrop = baseDrop;
    this.dailyAmplitude = amplitude;
    this.maxNoise = noise;
    this.minValue = 0.0;
  }

  /**
   * Creates a MoistureSensor with default settings:
   * 100% initial moisture, 0.5% base evaporation per hour, 1.0% daily amplitude,
   * 0.3% maximum random noise.
   */
  public MoistureSensor() {
    this.currentMoisture = 100;
    this.baseDrop = 0.5;
    this.dailyAmplitude = 1.0;
    this.maxNoise = 0.3;
    this.minValue = 0.0;
  }

  /**
   * Generates the next hourly moisture reading. The moisture level is decreased
   * by the base evaporation plus the time-of-day component, then a random noise
   * offset is added. Updates the timestamp to the current time.
   *
   * @return the generated moisture value in percentage
   */
  @Override
  public double generateData() {
    double angle = 2 * Math.PI * currentHour / 24.0 - Math.PI / 2;
    double evap = baseDrop + dailyAmplitude * Math.sin(angle);

    double noise = (random.nextDouble() - 0.5) * 2 * maxNoise;
    double loss = Math.max(0, evap + noise);

    currentMoisture = Math.max(0, currentMoisture - loss);
    lastTimestamp = LocalDateTime.now();

    currentHour = (currentHour + 1) % 24;
    return currentMoisture;
  }

  /**
   * Simulates watering the plant by setting the moisture level to 100%.
   */
  public void water() {
    currentMoisture = 100.0;
  }

  /**
   * Waters the plant up to the given target moisture level, but never above 100%.
   *
   * @param target the desired moisture value (capped at 100%)
   */
  public void water(double target) {
    currentMoisture = Math.min(100.0, target);
  }

  /**
   * Skips the specified number of hours without generating intermediate readings.
   * Useful for testing later on.
   *
   * @param hours the number of hours to skip
   */
  @Override
  public void skipHours(int hours) {
    currentHour = Math.floorMod(currentHour + hours, 24);
  }

  /**
   * Allows the UI to retrieve the current moisture value without advancing the simulation.
   *
   * @return the current moisture value in percentage
   */
  public double getCurrentMoisture() {
    lastTimestamp = LocalDateTime.now();
    return currentMoisture;
  }

  /**
   * Returns the timestamp of the last generated or fetched reading.
   *
   * @return the timestamp of the last reading
   */
  @Override
  public LocalDateTime getLastTimestamp() {
    return lastTimestamp;
  }

  /**
   * Resets the moisture sensor to ideal conditions: 100% soil moisture, start of daily cycle.
   */
  public void resetToIdeal() {
    currentMoisture = 100.0;
    currentHour = 0;
    lastTimestamp = LocalDateTime.now();
  }

  /**
   * Helper method to set moisture levels for the initial two plants.
   *
   * @param currentMoisture passed on moisture
   */
  public void setCurrentMoisture(double currentMoisture) {
    this.currentMoisture = currentMoisture;
  }
}