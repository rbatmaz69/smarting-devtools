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
  private final List<PetFeederListener> listeners = new ArrayList<>();
  private final String location;
  private final String model;
  private final UUID id;
  private int feedCount;
  private FoodType foodType;
  private int foodFillLevel = 100;

  private final List<LocalTime> feedingTimes = new ArrayList<>();
  private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
  private LocalTime lastTriggeredTime = null;

  private int feedingIntervalInMinutes = -1;
  private LocalTime nextIntervalTime = null;

  public PetFeeder(PetFeederConfiguration config) {
    this.location = config.location();
    this.model = config.name();
    this.id = config.id();
    this.feedCount = config.feedCount();
    this.foodType = config.foodtype();
    this.feederState = new SwitchOffState(this);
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

  public void clean() {
    feederState.onClean();
  }

  public void addListener(PetFeederListener listener) {
    if (listener == null) throw new IllegalArgumentException("Listener cannot be null");
    if (listeners.contains(listener)) throw new IllegalArgumentException("Listener already added");
    listeners.add(listener);
  }

  public void removeListener(PetFeederListener listener) {
    if (listener == null) throw new IllegalArgumentException("Listener cannot be null");
    listeners.remove(listener);
  }

  private void notifyListeners(Consumer<PetFeederListener> consumer) {
    listeners.forEach(consumer);
  }

  public void setFeederState(FeederState state) {
    this.feederState = state;
    notifyListeners(listener -> listener.onStateChanged(state.getState()));
  }

  public void dispenseFood(int amount) {
    feederState.onDispenseFood(amount);
    feedCount += amount;
    foodFillLevel = Math.max(0, foodFillLevel - amount);

    LocalTime now = LocalTime.now().withSecond(0).withNano(0);
    notifyListeners(listener -> listener.newFeedCount(feedCount));
    notifyListeners(listener -> listener.feedingEvent(id, now, amount));
    notifyListeners(listener -> listener.newFillLevel(foodFillLevel));
  }

  public void addFeedingTime(LocalTime time) {
    if (time == null) throw new IllegalArgumentException("Feeding time cannot be null.");
    if (!feedingTimes.contains(time)) {
      feedingTimes.add(time);
      notifyListeners(listener -> listener.newSchedule(getFeedingTimes()));
    }
  }

  public void removeFeedingTime(LocalTime time) {
    if (feedingTimes.remove(time)) {
      notifyListeners(listener -> listener.newSchedule(getFeedingTimes()));
    }
  }

  public void clearFeedingTimes() {
    feedingTimes.clear();
    notifyListeners(listener -> listener.newSchedule(getFeedingTimes()));
  }

  public void startFeedingScheduler() {
    scheduler.scheduleAtFixedRate(() -> {
      LocalTime now = LocalTime.now().withSecond(0).withNano(0);

      // Scheduled time feeding
      for (LocalTime time : feedingTimes) {
        if (now.equals(time) && !now.equals(lastTriggeredTime)) {
          dispenseFood(1);
          lastTriggeredTime = now;
          return;
        }
      }

      // Interval-based feeding
      if (feedingIntervalInMinutes > 0 && now.equals(nextIntervalTime)) {
        dispenseFood(1);
        nextIntervalTime = now.plusMinutes(feedingIntervalInMinutes);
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

  // --- Interface Implementierungen ---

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
    if (amount <= 0) throw new IllegalParameterException("Amount must be greater than zero.");
    dispenseFood(amount);
  }

  @Override
  public void refillFood(int amount) throws IllegalParameterException {
    if (amount <= 0) throw new IllegalParameterException("Amount must be greater than zero.");
    foodFillLevel += amount;
    notifyListeners(listener -> listener.newFillLevel(foodFillLevel));
  }

  @Override
  public void scheduleFeeding(LocalTime time, int amount, FoodType foodType) throws IllegalParameterException {
    if (time == null || amount <= 0) throw new IllegalParameterException("Invalid feeding time or amount.");
    addFeedingTime(time); // amount currently not stored per-time
  }

  @Override
  public void deleteFeeding(LocalTime time) throws IllegalParameterException {
    removeFeedingTime(time);
  }

  @Override
  public void scheduleFeedingInterval(LocalTime start, LocalTime end, Duration duration,
                                      int amount, FoodType foodType) throws IllegalParameterException {
    if (start == null || end == null || duration == null) {
      throw new IllegalParameterException("Interval values cannot be null.");
    }
    if (end.isBefore(start)) {
      throw new IllegalParameterException("Interval end must be after start.");
    }
    if (duration.isNegative() || duration.isZero()) {
      throw new IllegalParameterException("Duration must be positive.");
    }

    LocalTime time = start;
    while (!time.isAfter(end)) {
      addFeedingTime(time);
      time = time.plus(duration);
    }
  }

  @Override
  public void deleteFeedingInterval() throws IllegalParameterException {
    clearFeedingTimes();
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
    Map<LocalTime, Integer> map = new HashMap<>();
    for (LocalTime time : feedingTimes) {
      map.put(time, 1); // default amount
    }
    return map;
  }

  @Override
  public Object[] getFeedingSchedule() {
    return feedingTimes.toArray();
  }

  public PetFeederConfiguration getConfiguration() {
    LocalTime configTime = feedingTimes.isEmpty() ? LocalTime.MIDNIGHT : feedingTimes.get(0);
    return new PetFeederConfiguration(location, model, id, feedCount, configTime, foodType);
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
}
