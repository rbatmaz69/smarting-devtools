package de.hhn.it.devtools.javafx.petfeeder.viewmodel;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.*;
import de.hhn.it.devtools.javafx.petfeeder.custom.DailyFeeding;
import de.hhn.it.devtools.javafx.petfeeder.custom.IntervalFeeding;
import java.time.LocalDate;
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

// ViewModel für den PetFeeder – verwaltet UI-Zustände, Zeitpläne und Interaktionen mit dem Service
public class PetFeederViewModel implements PetFeederListener {

  // Logger zur Protokollierung
  private static final org.slf4j.Logger logger =
      org.slf4j.LoggerFactory.getLogger(PetFeederViewModel.class);

  // Konfiguration und Service-Referenz
  private final PetFeederConfiguration configuration;
  private final PetFeederService service;

  // Geplanter Aufgaben-Executor für Zeitpläne (einzelner Thread)
  private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

  private final IntegerProperty scheduledFeedAmount = new SimpleIntegerProperty(10);

  // Für zeitversetzte Aufgaben wie Emoji-Wechsel
  private final ExecutorService workerPool = Executors.newCachedThreadPool(); // oder fixed

  // UI-bezogene Properties (Datenbindung in JavaFX)
  private final StringProperty location;
  private final StringProperty name;
  private final ObjectProperty<FoodType> foodType;
  private final IntegerProperty foodCapacity;
  private final ObjectProperty<State> state;
  private final BooleanProperty dispenseNowButtonDisabled;

  // Fütterungspläne – UI-Liste für Daily / Interval
  private final ObservableList<DailyFeeding> dailyFeedings = FXCollections.observableArrayList();
  private final ObservableList<IntervalFeeding> intervalFeedings =
      FXCollections.observableArrayList();

  // Aktivierungs-Flags für die verschiedenen Modi
  private BooleanProperty dailyFeedingEnabled = new SimpleBooleanProperty(true);
  private BooleanProperty intervalFeedingEnabled = new SimpleBooleanProperty(false);

  // UI-Property für Warnmeldungen
  private final StringProperty warningMessage = new SimpleStringProperty();

  public StringProperty warningMessageProperty() {
    return warningMessage;
  }

  // Konstruktor – erstellt das ViewModel und bindet an den Service
  public PetFeederViewModel(final PetFeederConfiguration configuration,
                            final PetFeederService service) {
    this.configuration = configuration;
    this.service = service;

    // Initialisiere die gebundenen Properties
    location = new SimpleStringProperty(configuration.location());
    name = new SimpleStringProperty(configuration.name());
    foodType = new SimpleObjectProperty<>(configuration.foodType());
    foodCapacity = new SimpleIntegerProperty(configuration.foodCapacity());
    state = new SimpleObjectProperty<>(State.INACTIVE);
    dispenseNowButtonDisabled = new SimpleBooleanProperty(true);

    // Registriere dieses ViewModel als Callback im Service
    try {
      service.addCallback(configuration.id(), this);
    } catch (IllegalParameterException e) {
      throw new RuntimeException(e);
    }
  }

  // Getter für gebundene Properties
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

  // Callback: Zustand vom Backend hat sich geändert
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

  // Rückmeldung vom Service über Fütterungsereignisse
  @Override
  public void feedingEvent(final java.util.UUID feederId, final java.time.LocalTime time,
                           final int amount) {
    logger.info("Feeding event: Feeder ID: {}, Time: {}, Amount: {}", feederId, time, amount);
  }

  public IntegerProperty scheduledFeedAmountProperty() {
    return scheduledFeedAmount;
  }

  // Aktualisiert den Gerätezustand + UI
  public void setState(final State newState) {
    state.set(newState);
    switch (newState) {
      case ACTIVE, CLOSED -> dispenseNowButtonDisabled.set(false);
      case INACTIVE, ERROR, SCHEDULING, OPEN -> dispenseNowButtonDisabled.set(true);
      default -> logger.error("Illegal state: " + newState);
    }
  }

  // Aktivieren/Deaktivieren des Geräts über Service
  public void switchOn() throws IllegalParameterException {
    service.switchOn(configuration.id());
  }

  public void switchOff() throws IllegalParameterException {
    service.switchOff(configuration.id());
  }

  // Automatisches Nachfüllen bis 100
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
  }

  @Override
  public void newFillLevel(final int fillLevel) {
    Platform.runLater(() -> foodCapacityProperty().set(fillLevel));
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
  }

  // Manuelles Auslösen der Fütterung
  public void dispenseFood(int amount) throws IllegalParameterException {
    service.dispenseFood(configuration.id(), amount, configuration.foodType());
  }



  // Reinigung des Geräts
  public void clean() throws IllegalParameterException {
    service.clean(configuration.id());
  }

  public void deleteFeeder() throws IllegalParameterException {
    service.deletePetFeeder(configuration.id());
  }

  // Zeit für eine geplante tägliche Fütterung ändern
  public void rescheduleDailyFeeding(String oldTime, String newTime) {
    dailyFeedings.removeIf(f -> f.timeProperty().get().equals(oldTime));
    dailyFeedings.add(new DailyFeeding(newTime, "\uD83D\uDD34")); // 🔴
    scheduleDailyFeeding(newTime);
  }

  // Planung der täglichen Fütterung + Emoji-Handling
  public void scheduleDailyFeeding(String time) {
    LocalTime feedingTime = LocalTime.parse(time);
    long initialDelay = Duration.between(LocalTime.now(), feedingTime).toMillis();
    if (initialDelay < 0) {
      initialDelay += TimeUnit.DAYS.toMillis(1);
    }

    // 1️⃣ Fütterung zur gegebenen Uhrzeit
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

      // 1 Sekunde später → 🟢
      scheduler.schedule(() -> Platform.runLater(() -> {
        dailyFeedings.stream()
            .filter(df -> df.timeProperty().get().equals(time))
            .forEach(df -> df.setFoodDispensed("\uD83D\uDFE2")); // 🟢
      }), 1, TimeUnit.SECONDS);

      scheduler.schedule(() -> Platform.runLater(this::setActiveIfOpen),
          1, TimeUnit.SECONDS);

    }), initialDelay, TimeUnit.DAYS.toMillis(1), TimeUnit.MILLISECONDS);

    // 2️⃣ Reset der Emojis um Mitternacht auf 🔴
    long resetDelay = Duration.between(LocalTime.now(), LocalTime.MIDNIGHT).toMillis();
    if (resetDelay <= 0) {
      resetDelay += TimeUnit.DAYS.toMillis(1);
    }

    scheduler.scheduleAtFixedRate(() -> Platform.runLater(() ->
        dailyFeedings.stream()
            .filter(df -> df.timeProperty().get().equals(time))
            .forEach(df -> df.setFoodDispensed("\uD83D\uDD34")) // 🔴
    ), resetDelay, TimeUnit.DAYS.toMillis(1), TimeUnit.MILLISECONDS);
  }

  private void setActiveIfOpen() {
    if (state.get() == State.OPEN) {
      setState(State.ACTIVE);
    }
  }

  // Intervallfütterung planen
  public void scheduleIntervalFeeding(String start, String end, String intervalMinutes)
      throws IllegalParameterException {
    LocalTime startTime = LocalTime.parse(start);
    LocalTime endTime = LocalTime.parse(end);
    long interval = Long.parseLong(intervalMinutes);

    if (interval <= 0 || startTime.plusMinutes(interval).isAfter(endTime)) {
      throw new IllegalParameterException("Interval doesn't fit.");
    }

    // Reset um Mitternacht: alle roten Kreise setzen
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

    // Anfangszustand jetzt setzen
    int feedsPerDay = countFeedings(startTime, endTime, interval);
    Platform.runLater(() -> intervalFeedings.stream()
        .filter(f -> f.startProperty().get().equals(start)
            && f.endProperty().get().equals(end)
            && f.intervalProperty().get().equals(intervalMinutes))
        .forEach(f -> f.setFoodDispensed(
            IntStream.range(0, feedsPerDay).mapToObj(i -> "\uD83D\uDD34")
                .collect(Collectors.joining(" "))
        )));

    // Nächster geplanter Tick berechnen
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

    // Fütterung starten im festen Intervall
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

            // 🟢 nach 1 s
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
  }

  private long initialMidnightDelay() {
    LocalDateTime now = LocalDateTime.now();
    return Duration.between(now, now.toLocalDate().plusDays(1).atStartOfDay()).toMillis();
  }

  // Helfer: zählt wie viele Intervall-Fütterungen ins Zeitfenster passen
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
