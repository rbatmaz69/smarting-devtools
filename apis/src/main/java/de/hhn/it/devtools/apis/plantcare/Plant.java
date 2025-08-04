package de.hhn.it.devtools.apis.plantcare;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a plant with its name, species, moisture level, location, image path and custom care instructions.
 */
public class Plant {
  private final String name;
  private final PlantSpecies species;
  private double moistureLevel;
  private String location;
  private String imagePath;
  private String customInstructions;

  /**
   * Constructs a new Plant with the given name, species, and location.
   * The initial moisture level is set to 100%.
   *
   * @param name     the name of the plant
   * @param species  the species of the plant
   * @param location the location where the plant is placed
   */
  public Plant(String name, PlantSpecies species, String location) {
    this.name = name;
    this.species = species;
    this.moistureLevel = 50.0;
    this.location = location;
  }

  /**
   * Gets the name of the plant.
   *
   * @return the plant's name
   */
  public String getName() {
    return name;
  }

  /**
   * Gets the species of the plant.
   *
   * @return the plant's species
   */
  public PlantSpecies getSpecies() {
    return species;
  }

  /**
   * Gets the current moisture level of the plant.
   *
   * @return the moisture level (0 to 100)
   */
  public double getMoistureLevel() {
    return moistureLevel;
  }

  /**
   * Sets the moisture level of the plant.
   * The value is clamped between 0 and 100.
   *
   * @param level the new moisture level
   */
  public void setMoistureLevel(double level) {
    this.moistureLevel = Math.max(0, Math.min(100, level));
  }
  /**
   * Gets the location of the plant.
   *
   * @return the plant's location
   */
  public String getLocation() {
    return location;
  }

  /**
   * Determines whether the plant needs watering with a tolerance of -5.
   *
   * @return true if the current moisture level is below the species' minimum requirement
   */
  public boolean needsWatering() {
    return moistureLevel < species.getIdealMoisture() - 5;
  }

  public void setImagePath(String imagePath) {
    this.imagePath = imagePath;
  }

  public void setCustomInstructions(String instructions) {
    this.customInstructions = instructions;
  }

  public String getCustomInstructions() {
    return customInstructions;
  }

  public String getImagePath() {
    return imagePath;
  }
}