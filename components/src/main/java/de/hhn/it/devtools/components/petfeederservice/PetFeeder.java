package de.hhn.it.devtools.components.petfeederservice;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.*;

import de.hhn.it.devtools.components.petfeederservice.feederstates.SwitchOffState;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class PetFeeder implements PetFeederInterface {
  private FeederState feederState;
  private final List<PetFeederListener> listeners;
  private final String location;
  private final String model;
  private final UUID id;
  private int feedcount;
  private FoodType foodtyp;


  private final List<LocalTime> feedingTimes = new ArrayList<>();
  private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
  private LocalTime lastTriggeredTime = null;

  private int feedingIntervalInMinutes = -1;
  private LocalTime nextIntervalTime = null;

  public PetFeeder(PetFeederConfiguration config) {
    this.listeners = new ArrayList<>();
    this.location = config.location();
    this.model = config.name();
    this.id = config.id();
    this.feedcount = config.feedCount();
    feederState = new SwitchOffState(this);
    this.foodtyp= config.foodtype();
  }

  public State getState() {
    return feederState.getState();
  }

  public void switchOn() {
    feederState.onSwitchOn();
  }

  public void switchOff() {
    feederState.onSwitchOff();
  }

  public void dispenseFood(int amount) {
    feederState.onDispenseFood(amount);
    feedcount++;
  }

  public void clean() {
    feederState.onClean();
  }

  public void addListener(PetFeederListener listener) {
    if (listener == null) {
      throw new IllegalArgumentException("Listener cannot be null");
    }
    if (listeners.contains(listener)) {
      throw new IllegalArgumentException("Listener already added");
    }
    listeners.add(listener);
  }

  public void removeListener(PetFeederListener listener) {
    if (listener == null) {
      throw new IllegalArgumentException("Listener cannot be null");
    }
    listeners.remove(listener);
  }

  public PetFeederConfiguration getConfiguration() {
    LocalTime configTime = feedingTimes.isEmpty() ? LocalTime.MIDNIGHT : feedingTimes.get(0);
    return new PetFeederConfiguration(location, model, id, feedcount, configTime, foodtyp);
  }

  public String getLocation() {
    return location;
  }

  public String getModel() {
    return model;
  }

  public UUID getId() {
    return id;
  }

  @Override
  public FoodType getFoodType() {
    return foodtyp;
  }

  @Override
  public int getFeedCount() {
    return feedcount;
  }

  @Override
  public Map<LocalTime, Integer> getFeedingTimes() {
    Map<LocalTime, Integer> map = new HashMap<>();
    for (LocalTime time : feedingTimes) {
      map.put(time, 1); // Placeholder amount, extend if needed
    }
    return map;
  }

  @Override
  public Object[] getFeedingSchedule() {
    return feedingTimes.toArray();
  }

  private void notifyListeners(final Consumer<PetFeederListener> consumer) {
    listeners.forEach(consumer);
  }

  public void setFeederState(final FeederState feederState) {
    this.feederState = feederState;
    notifyListeners(listener -> listener.onStateChanged(this)); // Assume listener has this method
  }

  public void addFeedingTime(LocalTime time) {
    if (time == null) {
      throw new IllegalArgumentException("Feeding time cannot be null.");
    }
    if (!feedingTimes.contains(time)) {
      feedingTimes.add(time);
    }
  }

  public void removeFeedingTime(LocalTime time) {
    feedingTimes.remove(time);
  }

  public void clearFeedingTimes() {
    feedingTimes.clear();
  }

  public void startFeedingScheduler() {
    scheduler.scheduleAtFixedRate(() -> {
      LocalTime now = LocalTime.now().withSecond(0).withNano(0);

      // Specific time feeding
      for (LocalTime feedingTime : feedingTimes) {
        if (now.equals(feedingTime) && !now.equals(lastTriggeredTime)) {
          dispenseFood(1);
          lastTriggeredTime = now;
          System.out.println("Feeding at scheduled time: " + now);
          return;
        }
      }

      // Interval-based feeding
      if (feedingIntervalInMinutes > 0 && nextIntervalTime != null && now.equals(nextIntervalTime)) {
        dispenseFood(1);
        nextIntervalTime = now.plusMinutes(feedingIntervalInMinutes);
        System.out.println("Feeding by interval at: " + now);
      }
    }, 0, 30, TimeUnit.SECONDS);
  }

  public void stopFeedingScheduler() {
    scheduler.shutdownNow();
  }

  public void setFeedingInterval(int intervalInMinutes) {
    if (intervalInMinutes <= 0) {
      throw new IllegalArgumentException("Interval must be greater than 0.");
    }
    this.feedingIntervalInMinutes = intervalInMinutes;
    this.nextIntervalTime = LocalTime.now().plusMinutes(intervalInMinutes).withSecond(0).withNano(0);
  }


  @Override
  public void addCallback(PetFeederListener listener) throws IllegalParameterException {
    addListener(listener);
  }

  @Override
  public void removeCallback(PetFeederListener listener) throws IllegalParameterException {
    removeListener(listener);
  }

  @Override
  public void dispenseFood(int amount, FoodType foodType) throws IllegalParameterException {
    if (amount <= 0) {
      throw new IllegalParameterException("Amount must be greater than zero.");
    }
    dispenseFood(amount);
  }

  @Override
  public void refillFood(int amount) throws IllegalParameterException {
    if (amount <= 0) {
      throw new IllegalParameterException("Amount must be greater than zero.");
    }

  }

  @Override
  public void scheduleFeeding(LocalTime localtime, int amount, FoodType foodtype) throws IllegalParameterException {
    if (localtime == null || amount <= 0) {
      throw new IllegalParameterException("Invalid feeding time or amount.");
    }
    addFeedingTime(localtime);
  }

  @Override
  public void deleteFeeding(LocalTime localtime) throws IllegalParameterException {
    removeFeedingTime(localtime);
  }

  @Override
  public void scheduleFeedingInterval(LocalTime intervalStart, LocalTime intervalEnd, Duration duration,
                                      int amount, FoodType foodtype) throws IllegalParameterException {
    if (intervalStart == null || intervalEnd == null || duration == null) {
      throw new IllegalParameterException("Interval values cannot be null.");
    }

    if (intervalEnd.isBefore(intervalStart)) {
      throw new IllegalParameterException("Interval end must be after start.");
    }

    if (duration.isNegative() || duration.isZero()) {
      throw new IllegalParameterException("Duration must be positive.");
    }

    LocalTime time = intervalStart;
    while (!time.isAfter(intervalEnd)) {
      addFeedingTime(time);
      time = time.plus(duration);
    }
  }

  @Override
  public void deleteFeedingInterval() throws IllegalParameterException {
    clearFeedingTimes();
  }
}
