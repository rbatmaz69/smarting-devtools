package de.hhn.it.devtools.components.petfeeder;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.*;
import de.hhn.it.devtools.components.petfeederservice.FeederState;
import de.hhn.it.devtools.components.petfeederservice.PetFeederInterface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Consumer;

public class SimplePetFeeder implements PetFeederInterface {

  private static final Logger logger = LoggerFactory.getLogger(SimplePetFeeder.class);
  private FeederState feederState;
  private final UUID id;
  private final List<PetFeederListener> listeners;
  private final String location;
  private final String name;
  private int feedCount;
  private final FoodType foodType;
  private int fillLevel;
  private final Map<LocalTime, Integer> feedingTimes;
  private Object[] feedingIntervals = null;

  /**
   * Constructor to create a SimplePetFeeder based on the information in the given
   * PetFeederConfiguration.
   *
   * @param petFeederConfiguration Descriptor with basic facts about the pet feeder to be created
   */
  public SimplePetFeeder(PetFeederConfiguration petFeederConfiguration) {
    logger.debug("Constructor - {}", petFeederConfiguration);
    this.id = petFeederConfiguration.id();
    this.name = petFeederConfiguration.name();
    this.location = petFeederConfiguration.location();
    this.feedCount = petFeederConfiguration.feedCount();
    this.foodType = FoodType.MIXED;
    listeners = new ArrayList<>();
    feedingTimes = new HashMap<>();
  }

  @Override
  public void switchOn() throws IllegalStateException {
    feederState.onSwitchOn();
  }

  @Override
  public void switchOff() throws IllegalStateException {
    feederState.onSwitchOff();
  }

  @Override
  public void addCallback(PetFeederListener listener) throws IllegalParameterException {
    if (listener == null) {
      throw new IllegalParameterException("Listener was null reference.");
    }
    if (listeners.contains(listener)) {
      throw new IllegalParameterException("Listener already registered.");
    }
    listeners.add(listener);
  }

  @Override
  public void removeCallback(PetFeederListener listener) throws IllegalParameterException {
    if (listener == null) {
      throw new IllegalParameterException("Listener was null reference.");
    }
    if (!listeners.contains(listener)) {
      throw new IllegalParameterException("Listener is not registered:" + listener);
    }
    listeners.remove(listener);
  }

  @Override
  public void dispenseFood(int amount, FoodType foodtype) throws IllegalParameterException, IllegalStateException {
    if (foodtype != this.foodType) {
      throw new IllegalParameterException("food type doesn't match the configuration");
    }
    if (amount < 0 || amount > CAPACITY) {
      throw new IllegalParameterException("amount must be positive and smaller than the capacity");
    }
    int newFillLevel = this.fillLevel - amount;
    if (newFillLevel > 0) {
      this.fillLevel = newFillLevel;
      feederState.onDispenseFood(amount);
      feedCount++;
      notifyListeners((l) -> l.newFeedCount(feedCount));
    } else if (fillLevel <= CAPACITY * 0.2) {
      // do something to warn the user that the petFeeder is almost empty and needs refilling.
    }
  }

  @Override
  public void refillFood(int amount) throws IllegalParameterException {
    if (this.fillLevel + amount > CAPACITY) {
      throw new IllegalParameterException("Cannot store more food than capacity: " + CAPACITY);
    }
    if (amount < 0 || amount > CAPACITY) {
      throw new IllegalParameterException("invalid amount");
    }
    this.fillLevel += amount;
    notifyListeners((l) -> l.newFillLevel(fillLevel));
  }

  @Override
  public void clean() {
    feederState.onClean();
    notifyListeners((l) -> l.newState(feederState.getState()));
  }

  @Override
  public void scheduleFeeding(LocalTime time, int amount, FoodType foodtype) throws IllegalParameterException, IllegalStateException {
    if (foodtype != this.foodType) {
      throw new IllegalParameterException("food type doesn't match the configuration");
    }
    if (amount <= 0) {
      throw new IllegalParameterException("amount must be positive");
    }
    feedingTimes.put(time, amount);
    notifyListeners((l) -> l.newSchedule(getAllScheduledFeedings()));
  }

  @Override
  public void deleteFeeding(LocalTime localTime) {
    feedingTimes.remove(localTime);
    notifyListeners((l) -> l.newSchedule(getAllScheduledFeedings()));
  }

  @Override
  public void scheduleFeedingInterval(LocalTime intervalStart, LocalTime intervalEnd, Duration duration, int amount, FoodType foodtype)
          throws IllegalParameterException, IllegalStateException {
    if (foodtype != this.foodType) {
      throw new IllegalParameterException("food type doesn't match the configuration");
    }
    if (amount <= 0) {
      throw new IllegalParameterException("amount must be positive");
    }
    if (intervalStart.isAfter(intervalEnd) || !duration.isPositive()) {
      throw new IllegalParameterException("interval is not valid");
    }
    this.feedingIntervals = new Object[2];
    long intervalDuration = duration.getSeconds();
    List<LocalTime> feedingTimesOfInterval = new ArrayList<>();
    int i = 0;
    while (true) {
      LocalTime newFeedingTime = intervalStart.plusSeconds(intervalDuration * i);
      if (newFeedingTime.isAfter(intervalEnd)) {
        break;
      } else {
        feedingTimesOfInterval.add(newFeedingTime);
        i++;
      }
    }
    feedingIntervals[0] = feedingTimesOfInterval;
    feedingIntervals[1] = amount;
    notifyListeners((l) -> l.newInterval(feedingIntervals));
  }

  /**
   * helping method to get all feeding times, including those in the interval
   * @return hashmap with all feedingTimes and their corresponding portion amount
   */

  public Map<LocalTime, Integer> getAllScheduledFeedings() {
    Map<LocalTime, Integer> all = new HashMap<>(feedingTimes);
    if (feedingIntervals != null) {
      ArrayList<LocalTime> times = (ArrayList<LocalTime>) feedingIntervals[0];
      Integer amount = (Integer) feedingIntervals[1];
      for (LocalTime t : times) {
        all.put(t, amount);
      }
    }
    return all;
  }


  @Override
  public void deleteFeedingInterval() {
    this.feedingIntervals = null;
    notifyListeners((l) -> l.newSchedule(getAllScheduledFeedings()));
  }

  @Override
  public PetFeederConfiguration getConfiguration() {
    return new PetFeederConfiguration(location, name, id, feedCount);
  }

  @Override
  public UUID getId() {
    return id;
  }

  @Override
  public FoodType getFoodType() {
    return foodType;
  }

  @Override
  public int getFeedCount() {
    return feedCount;
  }

  @Override
  public Map<LocalTime, Integer> getFeedingTimes() {
    return feedingTimes;
  }

  @Override
  public Object[] getFeedingSchedule() {
    return feedingIntervals;
  }

  @Override
  public FeederState getState() {
    return feederState;
  }

 public void setFeederState(final FeederState feederState) {
    logger.debug("setMakerState - {}", feederState);
    this.feederState = feederState;
    notifyListeners((PetFeederListener l) -> l.newState(feederState.getState()));
  }

  private void notifyListeners(final Consumer<PetFeederListener> consumer) {
    listeners.forEach(consumer);
  }
}