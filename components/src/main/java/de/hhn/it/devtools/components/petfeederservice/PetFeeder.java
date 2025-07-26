package de.hhn.it.devtools.components.petfeederservice;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.*;
import de.hhn.it.devtools.components.petfeederservice.feederstates.ReadyState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class PetFeeder implements PetFeederInterface {

  private static final Logger log = LoggerFactory.getLogger(FeedingInterval.class);
  private FeederState feederState;
  private final List<PetFeederListener> listeners = new ArrayList<>();
  private final String location;
  private final String model;
  private final UUID id;
  private int feedCount;
  private final FoodType foodType;
  private int foodCapacity;
  private final List<LocalTime> feedingTimes;
  private final List<FeedingInterval> feedingInterval;
  private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
  private LocalTime lastTriggeredTime = null;

  public PetFeeder(PetFeederConfiguration config) {
    this.location = config.location();
    this.model = config.name();
    this.id = config.id();
    this.feedCount = config.feedCount();
    this.foodType = config.foodType();
    this.foodCapacity = config.foodCapacity();
    this.feedingInterval = config.intervals();
    this.feedingTimes = config.feedingTimes();
    this.feederState = new ReadyState(this);
  }

  public State getState() {
    return feederState.getState();
  }

  public void switchOn() throws IllegalStateException {
    feederState.onSwitchOn();
  }

  public void switchOff() throws IllegalStateException {
    feederState.onSwitchOff();
  }

  public void clean() throws IllegalStateException {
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
    notifyListeners((l) -> l.newState(state.getState()));
  }

  public void dispenseFood(int amount) throws IllegalParameterException, IllegalStateException {
    if (amount <= 0 || amount > CAPACITY) {
      throw new IllegalParameterException("amount must be positive and smaller than the capacity");
    }
    int newCapacity = foodCapacity - amount;
    if (newCapacity < 0) {
      throw new IllegalParameterException("Not enough food to dispense " + amount + " units. Current capacity: " + foodCapacity);
    }
    int dispensed = feederState.onDispenseFood(amount);
    if (dispensed > 0) {
      feedCount++;
      foodCapacity = Math.max(0, foodCapacity - dispensed);
      LocalTime now = LocalTime.now().withSecond(0).withNano(0);
      notifyListeners(listener -> listener.newFeedCount(feedCount));
      notifyListeners(listener -> listener.newFillLevel(foodCapacity));
      notifyListeners(listener -> listener.feedingEvent(id, now, dispensed));
    }
  }

  public void startFeedingScheduler() {
    scheduler.scheduleAtFixedRate(() -> {
      LocalTime now = LocalTime.now().withSecond(0).withNano(0);
      for (LocalTime entry : feedingTimes) {
        if (now.equals(entry) && !now.equals(lastTriggeredTime)) {
          try {
            dispenseFood(10); // Assuming a fixed amount of 100 units for each feeding
            lastTriggeredTime = now;
            System.out.println("Feeding at scheduled time: " + now);
          } catch (Exception e) {
            System.err.println("Error during feeding: " + e.getMessage());
          }
        }
      }
      for (FeedingInterval interval : feedingInterval) {
        List<LocalTime> times = interval.getFeedingTimesOfInterval();
        for (LocalTime time : times) {
          scheduler.scheduleAtFixedRate(() -> {
            for (int i = 0; i < times.size(); i++) {
              LocalTime nextIntervalTime = times.get(i);
              if (now.equals(nextIntervalTime) && !now.equals(lastTriggeredTime)) {
                try {
                  dispenseFood(10); // Assuming a fixed amount of 100 units for each feeding
                  lastTriggeredTime = now;
                  System.out.println("Feeding at intervals time: " + now);
                } catch (Exception e) {
                  System.err.println("Error during intervals feeding: " + e.getMessage());
                }
              }
            }
          }, computeInitialDelay(time), TimeUnit.DAYS.toMillis(1), TimeUnit.MILLISECONDS);
        }
      }
    }, 0, 30, TimeUnit.SECONDS);
    log.info("Feeding scheduler started.");
  }

  private long computeInitialDelay(LocalTime feedingTime) {
    LocalTime now = LocalTime.now();
    long delay = Duration.between(now, feedingTime).toMillis();
    if (delay < 0) {
      delay += TimeUnit.DAYS.toMillis(1);
    }
    return delay;
  }

  public void stopFeedingScheduler() {
    scheduler.shutdownNow();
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
    if (amount <= 0) throw new IllegalParameterException("Amount must be greater than zero.");
    dispenseFood(amount);
  }

  @Override
  public void refillFood(int amount) throws IllegalParameterException {
    if (amount <= 0 || amount > CAPACITY) {
      throw new IllegalParameterException("Amount must be greater than zero.");
    }
    if (foodCapacity + amount > CAPACITY) {
      throw new IllegalParameterException("Cannot refill beyond capacity of " + CAPACITY);
    }
    foodCapacity += amount;
    notifyListeners(listener -> listener.newFillLevel(foodCapacity));
  }

  @Override
  public void addFeedingTime(LocalTime time) throws IllegalParameterException {
    if (time == null) throw new IllegalParameterException("Invalid feeding time or amount.");
    if (!feedingTimes.contains(time)) {
      feedingTimes.add(time);
      notifyListeners(listener -> listener.newFeedingTimes(getFeedingTimes()));
    } else {
      throw new IllegalParameterException("Feeding time already exists: " + time);
    }
  }

  @Override
  public void deleteFeedingTime(LocalTime time) throws IllegalParameterException {
    if (feedingTimes.remove(time)) {
      notifyListeners((l) -> l.newFeedingTimes(getFeedingTimes()));
    }
    else {
      throw new IllegalParameterException("Feeding time not found: " + time);
    }
  }

  @Override
  public void scheduleFeedingInterval(LocalTime start, LocalTime end, Duration duration) throws IllegalParameterException {
    if (start == null || end == null || duration == null) {
      throw new IllegalParameterException("Invalid interval parameters.");
    }
    if (end.isBefore(start)) {
      throw new IllegalParameterException("End time must be after start time.");
    }
    if (duration.isNegative() || duration.isZero()) {
      throw new IllegalParameterException("Duration must be positive.");
    }
    List<LocalTime> feedingTimesOfInterval = new ArrayList<>();
    LocalTime t = start.plus(duration);
    while (!t.isAfter(end)) {
      feedingTimesOfInterval.add(t);
      t = t.plus(duration);
    }
    FeedingInterval interval = new FeedingInterval();
    interval.setFeedingTimesOfInterval(feedingTimesOfInterval);
    feedingInterval.add(interval);
    log.debug("Scheduled feeding interval from {} to {} with duration {}: {}",
            start, end, duration, feedingTimesOfInterval);
    notifyListeners(l -> l.newInterval(interval));
  }

  @Override
  public void deleteFeedingInterval() {
    if (!feedingInterval.isEmpty()) {
      FeedingInterval removed = feedingInterval.removeLast();
      notifyListeners(l -> l.newInterval(removed));
    }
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
  public int getFillLevel() {
    return foodCapacity;
  }

  @Override
  public List<LocalTime> getFeedingTimes() {
    List<LocalTime> list = new ArrayList<>();
    for (LocalTime time : feedingTimes) {
      list.add(time.withSecond(0).withNano(0));
    }
    for (FeedingInterval interval : feedingInterval) {
      list.addAll(interval.getFeedingTimesOfInterval());
    }
    return list;
  }

  @Override
  public List<FeedingInterval> getFeedingInterval() {
    return feedingInterval;
  }

  @Override
  public PetFeederConfiguration getConfiguration() {
    LocalTime configTime = feedingTimes.isEmpty() ? LocalTime.MIDNIGHT : feedingTimes.getFirst();
    return new PetFeederConfiguration(location, model, id, feedCount, configTime, foodType, foodCapacity,
            feedingTimes, feedingInterval, feederState.getState());
  }

  public String getLocation() {
    return location;
  }

  @Override
  public UUID getId() {
    return id;
  }
}
