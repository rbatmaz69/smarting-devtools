package de.hhn.it.devtools.apis.plantcare;

/**
 * Public API for controlling the plant care demo simulation.
 * Allows adjusting simulation time and retrieving sensor values like temperature and moisture.
 * This interface is used by the demo UI. The implementation resides in the components module.
 */
public interface DemoControlFacade {

  /**
   * Fast-forwards the simulation by the given number of hours.
   *
   * @param hours number of hours to skip
   */
  void skipHours(int hours);

  /**
   * Resets the simulation to hour 0 and moisture to 100%.
   */
  void reset();

  void setWeather(Weather weather);

  void water();

  /**
   * Waters a specific plant by name.
   *
   * @param plantName the name of the plant to water
   */
  void waterSpecific(String plantName);

  /**
   * Returns the current hour of the simulation.
   *
   * @return current simulated hour (0–23)
   */
  int getCurrentHour();

  /**
   * Returns the current temperature.
   *
   * @return temperature in degrees Celsius
   */
  double getCurrentTemperature();

  /**
   * Returns the current soil moisture level.
   *
   * @return moisture level in percent
   */
  double getCurrentMoisture();

  /**
   * Gets the current weather condition.
   *
   * @return The current Weather enum value.
   */
  Weather getCurrentWeather();

  /**
   * Sets the current day of the week in the simulation.
   *
   * @param day the day of the week, e.g., "Montag", "Dienstag", etc.
   */
  void setDay(String day);

  /**
   * Sets the time of day in the simulation.
   *
   * @param timeOfDay one of "Morgens", "Mittags", or "Abends"
   */
  void setTimeOfDay(String timeOfDay);

  /**
   * Triggers one simulation tick, advancing sensors and pushing readings into the PlantCareService.
   */
  void simulate();

  /**
   * Registers a plant together with its sensors for simulation ticking.
   * Also forwards the registration to the PlantCareService.
   *
   * @param plant       the plant
   * @param moisture    the moisture sensor
   * @param temperature the temperature sensor
   */
  void registerPlant(Plant plant, Sensor moisture, Sensor temperature);
}
