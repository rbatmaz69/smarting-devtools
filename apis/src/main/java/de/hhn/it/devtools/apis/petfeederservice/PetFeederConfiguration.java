package de.hhn.it.devtools.apis.petfeederservice;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Holds a configuration for a pet feeder.
 *
 * @param location location of the pet feeder
 * @param name name of the pet feeder
 * @param id unique id of the pet feeder
 * @param feedCount number of times the feeder has dispensed food
 * @param time time of the last feeding
 * @param foodType type of food used in the feeder
 * @param foodCapacity current food level in the feeder
 * @param feedingTimes list of times when the feeder is set to feed
 * @param intervals list of feeding intervals for the pet feeder
 */
public record PetFeederConfiguration(
        String location,
        String name,
        UUID id,
        int feedCount,
        LocalTime time,
        FoodType foodType,
        int foodCapacity,
        List<LocalTime> feedingTimes,
        List<FeedingInterval> intervals,
        State state
) implements Serializable {

    public PetFeederConfiguration {
        Objects.requireNonNull(location, "Location cannot be null.");
        Objects.requireNonNull(name, "Name cannot be null.");
        if (id == null) {
            throw new IllegalArgumentException("Id cannot be null.");
        }
        if (location.trim().isEmpty() || name.trim().isEmpty() || feedCount < 0) {
            throw new IllegalArgumentException("Location and name cannot be empty.");
        }
    }

  public PetFeederConfiguration(String location, String name) {
    this(location, name, UUID.randomUUID(), 0, LocalTime.MIDNIGHT,FoodType.DRY, 100,
            new ArrayList<>(), new ArrayList<>(), State.ACTIVE);
  }

  public PetFeederConfiguration withId(UUID id) {
    return new PetFeederConfiguration(location, name, id, feedCount,time,foodType, foodCapacity, feedingTimes,
            intervals, state);
  }

  public PetFeederConfiguration withFeedCount(int feedCount) {
    return new PetFeederConfiguration(location, name, id, feedCount, time, foodType, foodCapacity, feedingTimes,
            intervals, state);
  }
}