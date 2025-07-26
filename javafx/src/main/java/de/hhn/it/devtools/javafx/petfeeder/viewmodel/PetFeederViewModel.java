package de.hhn.it.devtools.javafx.petfeeder.viewmodel;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.*;
import de.hhn.it.devtools.javafx.petfeeder.custom.DailyFeeding;
import de.hhn.it.devtools.javafx.petfeeder.custom.IntervalFeeding;
import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalTime;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class PetFeederViewModel implements PetFeederListener {

  private static final org.slf4j.Logger logger =
      org.slf4j.LoggerFactory.getLogger(PetFeederViewModel.class);

  private final PetFeederConfiguration configuration;
  private final PetFeederService service;
  private final Runnable persistCallback;

  private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

  private final IntegerProperty scheduledFeedAmount = new SimpleIntegerProperty(10);

  private final ExecutorService workerPool = Executors.newCachedThreadPool();

  private final StringProperty location;
  private final StringProperty name;
  private final ObjectProperty<FoodType> foodType;
  private final IntegerProperty foodCapacity;
  private final ObjectProperty<State> state;
  private final BooleanProperty dispenseNowButtonDisabled;

  private final ObservableList<DailyFeeding> dailyFeedings = FXCollections.observableArrayList();
  private final ObservableList<IntervalFeeding> intervalFeedings =
      FXCollections.observableArrayList();

  private BooleanProperty dailyFeedingEnabled = new SimpleBooleanProperty(true);
  private BooleanProperty intervalFeedingEnabled = new SimpleBooleanProperty(false);

  private final StringProperty warningMessage = new SimpleStringProperty();

  public StringProperty warningMessageProperty() {
    return warningMessage;
  }

  public PetFeederViewModel(final PetFeederConfiguration configuration,
                            final PetFeederService service,
                            final Runnable persistCallback) {
    this.configuration = configuration;
    this.service = service;
    this.persistCallback = persistCallback;

    location = new SimpleStringProperty(configuration.location());
    name = new SimpleStringProperty(configuration.name());
    foodType = new SimpleObjectProperty<>(configuration.foodType());
    foodCapacity = new SimpleIntegerProperty(configuration.foodCapacity());
    state = new SimpleObjectProperty<>(State.INACTIVE);
    dispenseNowButtonDisabled = new SimpleBooleanProperty(true);

    try {
      service.addCallback(configuration.id(), this);
    } catch (IllegalParameterException e) {
      throw new RuntimeException(e);
    }
    try {
      State currentState = service.getState(configuration.id());
      setState(currentState);
    } catch (Exception e) {
      logger.error("Failed to fetch initial state", e);
    }
  }

  public StringProperty locationProperty() {
    return location;
  }

  public StringProperty nameProperty() {
    return name;
  }

  public ObjectProperty<FoodType> foodTypeProperty() {
    return foodType;
  }

  public IntegerProperty foodCapacityProperty() {
    return foodCapacity;
  }

  public ObjectProperty<State> stateProperty() {
    return state;
  }

  public BooleanProperty dispenseNowButtonDisabledProperty() {
    return dispenseNowButtonDisabled;
  }

  public ObservableList<DailyFeeding> dailyFeedingsProperty() {
    return dailyFeedings;
  }

  public ObservableList<IntervalFeeding> intervalFeedingsProperty() {
    return intervalFeedings;
  }

  public void setDailyFeedingEnabledProperty(BooleanProperty prop) {
    dailyFeedingEnabled = prop;
  }

  public void setIntervalFeedingEnabledProperty(BooleanProperty prop) {
    intervalFeedingEnabled = prop;
  }

  @Override
  public void newState(final State newState) {
    Platform.runLater(() -> setState(newState));
    if (persistCallback != null) persistCallback.run();
  }

  @Override
  public void newFeedCount(int count) {
    logger.info("New feed count: {}", count);
    if (persistCallback != null) persistCallback.run();
  }

  @Override
  public void newFeedingTimes(final java.util.List<java.time.LocalTime> feedingTimes) {
    logger.info("New feeding times: {}", feedingTimes);
    if (persistCallback != null) persistCallback.run();
  }

  @Override
  public void newInterval(final FeedingInterval feedingInterval) {
    logger.info("New feeding intervals: {}", feedingInterval);
    if (persistCallback != null) persistCallback.run();
  }

  @Override
  public void feedingEvent(final java.util.UUID feederId, final java.time.LocalTime time,
                           final int amount) {
    logger.info("Feeding event: Feeder ID: {}, Time: {}, Amount: {}", feederId, time, amount);
    if (persistCallback != null) persistCallback.run();
  }

  public IntegerProperty scheduledFeedAmountProperty() {
    return scheduledFeedAmount;
  }

  public void setState(final State newState) {
    state.set(newState);
    switch (newState) {
      case ACTIVE, CLOSED -> dispenseNowButtonDisabled.set(false);
      case INACTIVE, ERROR, SCHEDULING, OPEN -> dispenseNowButtonDisabled.set(true);
      default -> logger.error("Illegal state: " + newState);
    }
    if (persistCallback != null) persistCallback.run();
  }

  public void switchOn() throws IllegalParameterException {
    service.switchOn(configuration.id());
    if (persistCallback != null) persistCallback.run();
  }

  public void switchOff() throws IllegalParameterException {
    service.switchOff(configuration.id());
    if (persistCallback != null) persistCallback.run();
  }

  public void refillFoodToMax() {
    int delta = 100 - foodCapacityProperty().get();
    if (delta <= 0) {
      warningMessage.set("Already full");
      return;
    }
    try {
      service.refill(configuration.id(), delta);
    } catch (IllegalParameterException e) {
      warningMessage.set("Refill failed: " + e.getMessage());
    }
    if (persistCallback != null) persistCallback.run();
  }

  @Override
  public void newFillLevel(final int fillLevel) {
    Platform.runLater(() -> foodCapacityProperty().set(fillLevel));
    if (persistCallback != null) persistCallback.run();
  }

  public void refillFood() {
    try {
      service.refill(configuration.id(), 100);
      foodCapacityProperty().set(100);
      warningMessage.set("Refilled to 100%");
      logger.info("Feeder {} successfully refilled", name.get());
    } catch (IllegalParameterException e) {
      warningMessage.set("Refill failed: " + e.getMessage());
    }
    if (persistCallback != null) persistCallback.run();
  }

  public void dispenseFood(int amount) throws IllegalParameterException {
    service.dispenseFood(configuration.id(), amount, configuration.foodType());
    if (persistCallback != null) persistCallback.run();
  }

  public void clean() throws IllegalParameterException {
    service.clean(configuration.id());
    if (persistCallback != null) persistCallback.run();
  }

  public void deleteFeeder() throws IllegalParameterException {
    service.deletePetFeeder(configuration.id());
    if (persistCallback != null) persistCallback.run();
  }

  public void rescheduleDailyFeeding(String oldTime, String newTime) {
    dailyFeedings.removeIf(f -> f.timeProperty().get().equals(oldTime));
    dailyFeedings.add(new DailyFeeding(newTime, "\uD83D\uDD34")); // 🔴
    scheduleDailyFeeding(newTime);
    if (persistCallback != null) persistCallback.run();
  }

  public void scheduleDailyFeeding(String time) {
    LocalTime feedingTime = LocalTime.parse(time);
    long initialDelay = Duration.between(LocalTime.now(), feedingTime).toMillis();
    if (initialDelay < 0) {
      initialDelay += TimeUnit.DAYS.toMillis(1);
    }

    scheduler.scheduleAtFixedRate(() -> Platform.runLater(() -> {
      if (state.get() != State.ACTIVE || !dailyFeedingEnabled.get()) {
        logger.warn("Skipping: inactive or disabled");
        return;
      }

      if (foodCapacity.get() < 10) {
        warningMessage.set("Daily feed skipped – not enough food.");
        return;
      }

      dailyFeedings.stream()
          .filter(df -> df.timeProperty().get().equals(time))
          .forEach(df -> df.setFoodDispensed("\uD83D\uDFE1")); // 🟡

      try {
        dispenseFood(scheduledFeedAmount.get());
      } catch (IllegalParameterException e) {
        warningMessage.set("Daily feeding failed: " + e.getMessage());
        return;
      }

      setState(State.OPEN);
      foodCapacity.set(Math.max(0, foodCapacity.get() - 10));

      scheduler.schedule(() -> Platform.runLater(() -> {
        dailyFeedings.stream()
            .filter(df -> df.timeProperty().get().equals(time))
            .forEach(df -> df.setFoodDispensed("\uD83D\uDFE2")); // 🟢
      }), 1, TimeUnit.SECONDS);

      scheduler.schedule(() -> Platform.runLater(this::setActiveIfOpen),
          1, TimeUnit.SECONDS);

    }), initialDelay, TimeUnit.DAYS.toMillis(1), TimeUnit.MILLISECONDS);

    long resetDelay = Duration.between(LocalTime.now(), LocalTime.MIDNIGHT).toMillis();
    if (resetDelay <= 0) {
      resetDelay += TimeUnit.DAYS.toMillis(1);
    }

    scheduler.scheduleAtFixedRate(() -> Platform.runLater(() ->
        dailyFeedings.stream()
            .filter(df -> df.timeProperty().get().equals(time))
            .forEach(df -> df.setFoodDispensed("\uD83D\uDD34")) // 🔴
    ), resetDelay, TimeUnit.DAYS.toMillis(1), TimeUnit.MILLISECONDS);
    if (persistCallback != null) persistCallback.run();
  }

  private void setActiveIfOpen() {
    if (state.get() == State.OPEN) {
      setState(State.ACTIVE);
    }
    if (persistCallback != null) persistCallback.run();
  }

  public void scheduleIntervalFeeding(String start, String end, String intervalMinutes)
      throws IllegalParameterException {
    LocalTime startTime = LocalTime.parse(start);
    LocalTime endTime = LocalTime.parse(end);
    long interval = Long.parseLong(intervalMinutes);

    if (interval <= 0 || startTime.plusMinutes(interval).isAfter(endTime)) {
      throw new IllegalParameterException("Interval doesn't fit.");
    }

    scheduler.scheduleAtFixedRate(() -> Platform.runLater(() -> {
      intervalFeedings.forEach(f -> {
        long i = Long.parseLong(f.intervalProperty().get());
        int feeds = countFeedings(startTime, endTime, i);
        String bar = IntStream.range(0, feeds)
            .mapToObj(n -> "\uD83D\uDD34") // 🔴
            .collect(Collectors.joining(" "));
        f.setFoodDispensed(bar);
      });
    }), initialMidnightDelay(), TimeUnit.DAYS.toMillis(1), TimeUnit.MILLISECONDS);

    int feedsPerDay = countFeedings(startTime, endTime, interval);
    Platform.runLater(() -> intervalFeedings.stream()
        .filter(f -> f.startProperty().get().equals(start)
            && f.endProperty().get().equals(end)
            && f.intervalProperty().get().equals(intervalMinutes))
        .forEach(f -> f.setFoodDispensed(
            IntStream.range(0, feedsPerDay).mapToObj(i -> "\uD83D\uDD34")
                .collect(Collectors.joining(" "))
        )));

    LocalDateTime now = LocalDateTime.now();
    LocalDateTime next = LocalDateTime.of(now.toLocalDate(), startTime).plusMinutes(interval);
    while (next.isBefore(now) || next.toLocalTime().isAfter(endTime)) {
      next = next.plusMinutes(interval);
      if (next.toLocalTime().isAfter(endTime)) {
        next = LocalDateTime.of(next.toLocalDate().plusDays(1), startTime).plusMinutes(interval);
      }
      if (Duration.between(now, next).toDays() > 2) {
        throw new IllegalStateException("Feeding schedule could not be calculated.");
      }
    }

    long initialDelayMs = Duration.between(now, next).toMillis();
    long periodMs = Duration.ofMinutes(interval).toMillis();

    scheduler.scheduleAtFixedRate(() -> Platform.runLater(() -> {
      if (LocalTime.now().isAfter(endTime)) {
        return;
      }

      AtomicBoolean didDispense = new AtomicBoolean(false);
      intervalFeedings.stream()
          .filter(f -> f.startProperty().get().equals(start)
              && f.endProperty().get().equals(end)
              && f.intervalProperty().get().equals(intervalMinutes))
          .forEach(f -> {
            String[] squares = f.foodDispensedProperty().get().split(" ");
            for (int i = 0; i < squares.length; i++) {
              if ("\uD83D\uDD34".equals(squares[i])) {
                squares[i] = "\uD83D\uDFE1"; // 🟡
                f.setFoodDispensed(String.join(" ", squares));
                break;
              }
            }

            if (!didDispense.get()
                && state.get() == State.ACTIVE
                && intervalFeedingEnabled.get()) {
              if (foodCapacity.get() < 10) {
                warningMessage.set("Feed skipped – not enough food.");
              } else {
                try {
                  dispenseFood(scheduledFeedAmount.get());
                  didDispense.set(true);
                  setState(State.OPEN);
                  foodCapacity.set(Math.max(0, foodCapacity.get() - 10));
                } catch (IllegalParameterException e) {
                  warningMessage.set("Feeding failed: " + e.getMessage());
                }
              }
            }

            workerPool.execute(() -> {
              try {
                Thread.sleep(1000);
              } catch (InterruptedException ignored) {
              }
              Platform.runLater(() -> {
                for (int i = 0; i < squares.length; i++) {
                  if ("\uD83D\uDFE1".equals(squares[i])) {
                    squares[i] = "\uD83D\uDFE2"; // 🟢
                    break;
                  }
                }
                f.setFoodDispensed(String.join(" ", squares));
                if (didDispense.get()) {
                  setState(State.ACTIVE);
                }
              });
            });
          });

    }), initialDelayMs, periodMs, TimeUnit.MILLISECONDS);
    if (persistCallback != null) persistCallback.run();
  }

  private long initialMidnightDelay() {
    LocalDateTime now = LocalDateTime.now();
    return Duration.between(now, now.toLocalDate().plusDays(1).atStartOfDay()).toMillis();
  }

  private int countFeedings(LocalTime start, LocalTime end, long intervalMinutes) {
    int count = 0;
    LocalTime t = start.plusMinutes(intervalMinutes);
    while (!t.isAfter(end)) {
      count++;
      t = t.plusMinutes(intervalMinutes);
    }
    return count;
  }
}
