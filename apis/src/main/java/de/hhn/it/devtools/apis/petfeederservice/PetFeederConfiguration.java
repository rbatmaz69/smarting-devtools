package de.hhn.it.devtools.apis.petfeederservice;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Holds a configuration for a pet feeder.
 *
 * @param location location of the pet feeder
 * @param name name of the pet feeder
 * @param id unique id of the pet feeder
 * @param feedCount number of times the feeder has dispensed food
 */
public record PetFeederConfiguration(String location, String name, UUID id, int feedCount, LocalTime time, FoodType foodtype)
        implements Serializable {

  public PetFeederConfiguration(String location, String name, UUID id, int feedCount, LocalTime time, FoodType foodtype) {
    Objects.requireNonNull(location, "Location cannot be null.");
    Objects.requireNonNull(name, "Name cannot be null.");
    if (id == null) {
      throw new IllegalArgumentException("Id cannot be null.");
    }
    if (location.trim().isEmpty() || name.trim().isEmpty() || feedCount < 0) {
      throw new IllegalArgumentException("Location and name cannot be empty.");
    }
    this.location = location;
    this.name = name;
    this.id = id;
    this.feedCount = feedCount;
    this.time=time;
    this.foodtype = foodtype;
  }

  public PetFeederConfiguration(String location, String name) {
    this(location, name, UUID.randomUUID(), 0, LocalTime.MIDNIGHT,FoodType.DRY);
  }

  public PetFeederConfiguration withId(UUID id) {
    return new PetFeederConfiguration(location, name, id, feedCount,time,foodtype);
  }

  public PetFeederConfiguration withFeedCount(int feedCount) {
    return new PetFeederConfiguration(location, name, id, feedCount, time,foodtype);
  }
}