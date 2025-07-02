package de.hhn.it.devtools.javafx.petfeeder.viewmodel;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.*;
import de.hhn.it.devtools.javafx.petfeeder.custom.DailyFeeding;
import de.hhn.it.devtools.javafx.petfeeder.custom.IntervalFeeding;
import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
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
  private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
  private final ExecutorService workerPool = Executors.newCachedThreadPool();
  // oder newFixedThreadPool(2)
  private PetFeederService service;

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
                            final PetFeederService service) {
    this.configuration = configuration;
    this.service = service;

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
    this.dailyFeedingEnabled = prop;
  }

  public void setIntervalFeedingEnabledProperty(BooleanProperty prop) {
    this.intervalFeedingEnabled = prop;
  }

  @Override
  public void newState(final State newState) {
    Platform.runLater(() -> setState(newState));
  }

  @Override
  public void newFeedCount(int count) {
    logger.info("New feed count: {}", count);
  }

  @Override
  public void newFeedingTimes(final java.util.List<java.time.LocalTime> feedingTimes) {
    logger.info("New feeding times: {}", feedingTimes);
  }

  @Override
  public void newInterval(final FeedingInterval feedingInterval) {
    logger.info("New feeding interval: {}", feedingInterval);
  }


  @Override
  public void feedingEvent(final java.util.UUID feederId, final java.time.LocalTime time,
                           final int amount) {
    logger.info("Feeding event: Feeder ID: {}, Time: {}, Amount: {}", feederId, time, amount);
  }

  public void setState(final State newState) {
    state.set(newState);

    switch (newState) {
      case ACTIVE, CLOSED:
        dispenseNowButtonDisabled.set(false);
        break;
      case INACTIVE, ERROR, SCHEDULING, OPEN:
        dispenseNowButtonDisabled.set(true);
        break;
      default:
        logger.error("Illegal state: " + newState);
    }
  }

  public void switchOn() throws IllegalParameterException {
    service.switchOn(configuration.id());
  }

  public void switchOff() throws IllegalParameterException {
    service.switchOff(configuration.id());
  }

  public void refillFoodToMax() {
    int delta = 100 - foodCapacityProperty().get();
    if (delta <= 0) {
      warningMessage.set("Already full");
      return;
    }
    try {
      service.refill(configuration.id(), delta);  // nutze Service korrekt
    } catch (IllegalParameterException e) {
      warningMessage.set("Refill failed: " + e.getMessage());
    }
  }

  @Override
  public void newFillLevel(final int fillLevel) {
    Platform.runLater(() -> foodCapacityProperty().set(fillLevel));
  }


  public void refillFood() {
    try {
      service.refill(configuration.id(), 100);
      foodCapacityProperty().set(100); // UI synchron halten
      warningMessage.set("Refilled to 100%");
      logger.info("Feeder {} successfully refilled to 100%", name.get());
    } catch (IllegalParameterException e) {
      warningMessage.set("Refill failed: " + e.getMessage());
      logger.warn("Refill failed for {}: {}", name.get(), e.getMessage());
    }
  }


  public void dispenseFood() throws IllegalParameterException {
    service.dispenseFood(configuration.id(), 10, configuration.foodType());

  }

  public void clean() throws IllegalParameterException {
    service.clean(configuration.id());
  }

  public void deleteFeeder() throws IllegalParameterException {
    service.deletePetFeeder(configuration.id());
  }

  public void rescheduleDailyFeeding(String oldTime, String newTime) {
    // Alten aus Liste entfernen
    dailyFeedings.removeIf(f -> f.timeProperty().get().equals(oldTime));

    // Neuen hinzufügen
    dailyFeedings.add(new DailyFeeding(newTime, "\uD83D\uDD34")); // 🔴 Emoji zurückgesetzt
    scheduleDailyFeeding(newTime);
  }


  public void scheduleDailyFeeding(String time) {
    LocalTime feedingTime = LocalTime.parse(time);
    long initialDelay = Duration.between(LocalTime.now(), feedingTime).toMillis();
    if (initialDelay < 0) {
      initialDelay += TimeUnit.DAYS.toMillis(1);
    }

    scheduler.scheduleAtFixedRate(() -> {
      Platform.runLater(() -> {

        if (stateProperty().get() == State.ACTIVE && dailyFeedingEnabled.get()) {


          if (foodCapacityProperty().get() < 10) {
            logger.warn("Daily feed skipped – not enough food.");
            warningMessage.set("Daily feed skipped – not enough food.");
            return; // kein Emoji-Wechsel, keine Fütterung
          }


          for (DailyFeeding dailyFeeding : dailyFeedings) {
            if (dailyFeeding.timeProperty().get().equals(time)) {
              dailyFeeding.setFoodDispensed("\uD83D\uDFE1"); // yellow
            }
          }


          try {
            dispenseFood(); // kann intern auch scheitern
          } catch (IllegalParameterException e) {
            logger.warn("Daily feeding failed: " + e.getMessage());
            warningMessage.set("Daily feeding failed: " + e.getMessage());
            return; // 🟡 wurde evtl. schon gesetzt, aber keine weiteren Aktionen
          }

          setState(State.OPEN);
          int currentCapacity = foodCapacityProperty().get();
          foodCapacityProperty().set(Math.max(0, currentCapacity - 10));

          // 🟢 setzen nach 1 Sekunde
          scheduler.schedule(() -> Platform.runLater(() -> {
            for (DailyFeeding dailyFeeding : dailyFeedings) {
              if (dailyFeeding.timeProperty().get().equals(time)) {
                dailyFeeding.setFoodDispensed("\uD83D\uDFE2"); // green
              }
            }
            setState(State.ACTIVE);
          }), 1, TimeUnit.SECONDS);

        } else {
          logger.warn("Daily feeding is disabled or feeder is not active, skipping.");
        }

      });
    }, initialDelay, TimeUnit.DAYS.toMillis(1), TimeUnit.MILLISECONDS);
  }


  public void scheduleIntervalFeeding(String start, String end, String intervalMinutes)
      throws IllegalParameterException {


    LocalTime startTime = LocalTime.parse(start);
    LocalTime endTime = LocalTime.parse(end);
    long interval;
    try {
      interval = Long.parseLong(intervalMinutes);
    } catch (NumberFormatException nfe) {
      throw new IllegalParameterException("Interval must be a number");
    }
    if (interval <= 0) {
      throw new IllegalParameterException("Interval must be greater than 0");
    }


    int feedsPerDay = countFeedings(startTime, endTime, interval);


    Platform.runLater(() -> intervalFeedings.stream()
        .filter(f -> f.startProperty().get().equals(start)
            && f.endProperty().get().equals(end)
            && f.intervalProperty().get().equals(intervalMinutes))
        .findFirst()
        .ifPresent(f -> f.setFoodDispensed(
            java.util.stream.IntStream.range(0, feedsPerDay)
                .mapToObj(i -> "\uD83D\uDD34")
                .collect(java.util.stream.Collectors.joining(" "))
        )));


    LocalDateTime now = LocalDateTime.now();
    LocalDateTime next = LocalDateTime.of(now.toLocalDate(), startTime);

    while (!next.isAfter(now)) {
      next = next.plusMinutes(interval);
      if (next.toLocalTime().isAfter(endTime)) {           // Tagesfenster überschritten
        next = LocalDateTime.of(now.toLocalDate().plusDays(1), startTime);
      }
    }

    long initialDelayMs = Duration.between(now, next).toMillis();
    long periodMs = Duration.ofMinutes(interval).toMillis();


    scheduler.scheduleAtFixedRate(() -> Platform.runLater(() -> {

      LocalTime current = LocalTime.now();
      if (current.isAfter(endTime)) {
        return;                                         // heute nichts mehr
      }

      if (stateProperty().get() == State.ACTIVE && intervalFeedingEnabled.get()) {


        intervalFeedings.stream()
            .filter(f -> f.startProperty().get().equals(start)
                && f.endProperty().get().equals(end)
                && f.intervalProperty().get().equals(intervalMinutes))
            .findFirst()
            .ifPresent(f -> {

              String[] squares = f.foodDispensedProperty().get().split(" ");
              for (int i = 0; i < squares.length; i++) {
                if (squares[i].equals("\uD83D\uDD34")) {
                  squares[i] = "\uD83D\uDFE1";
                  f.setFoodDispensed(String.join(" ", squares));


                  if (foodCapacityProperty().get() < 10) {
                    logger.warn("Feed skipped – not enough food.");
                    warningMessage.set("Feed skipped – not enough food.");
                    return;  // kein Farbwechsel, keine Aktion
                  }

                  try {
                    dispenseFood(); // Service aufrufen
                  } catch (IllegalParameterException e) {
                    warningMessage.set("Feeding failed: " + e.getMessage());
                    return;
                  }


                  setState(State.OPEN);
                  foodCapacityProperty().set(
                      Math.max(0, foodCapacityProperty().get() - 10));


                  /* ------- 1 s später auf 🟢 umschalten --------------- */
                  int idx = i;
                  workerPool.execute(() -> {
                    try {
                      Thread.sleep(1000);  // 1 Sekunde warten
                    } catch (InterruptedException ignored) {
                    }

                    Platform.runLater(() -> {
                      squares[idx] = "\uD83D\uDFE2";
                      f.setFoodDispensed(String.join(" ", squares));
                      setState(State.ACTIVE);
                    });
                  });

                  break;
                }
              }
            });

      } else {
        logger.info("Interval feed skipped – feeder inactive or disabled");
      }

    }), initialDelayMs, periodMs, TimeUnit.MILLISECONDS);
  }

  private int countFeedings(LocalTime start, LocalTime end, long intervalMinutes) {
    int count = 0;
    LocalTime t = start;
    while (t.isBefore(end)) {
      count++;
      t = t.plusMinutes(intervalMinutes);
    }
    return count;
  }
}
