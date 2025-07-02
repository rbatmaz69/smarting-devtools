package de.hhn.it.devtools.javafx.petfeeder.viewmodel;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.*;
import de.hhn.it.devtools.javafx.petfeeder.custom.DailyFeeding;
import de.hhn.it.devtools.javafx.petfeeder.custom.IntervalFeeding;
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
    private PetFeederService service;

    private final StringProperty location;
    private final StringProperty name;
    private final ObjectProperty<FoodType> foodType;
    private final IntegerProperty foodCapacity;
    private final ObjectProperty<State> state;
    private final BooleanProperty dispenseNowButtonDisabled;
    private final ObservableList<DailyFeeding> dailyFeedings = FXCollections.observableArrayList();
    private final ObservableList<IntervalFeeding> intervalFeedings = FXCollections.observableArrayList();
    private BooleanProperty dailyFeedingEnabled = new SimpleBooleanProperty(true);
    private BooleanProperty intervalFeedingEnabled = new SimpleBooleanProperty(false);
    private final StringProperty warningMessage = new SimpleStringProperty();
    public StringProperty warningMessageProperty() { return warningMessage; }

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
    public void newFillLevel(final int fillLevel) {
        logger.info("New fill level: {}", fillLevel);
    }

    @Override
    public void feedingEvent(final java.util.UUID feederId, final java.time.LocalTime time, final int amount) {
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
    public void dispenseFood() throws IllegalParameterException {
      service.dispenseFood(configuration.id(), 10, configuration.foodType());
    }
    public void clean() throws IllegalParameterException {
      service.clean(configuration.id());
    }
    public void deleteFeeder() throws IllegalParameterException {
        service.deletePetFeeder(configuration.id());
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
                    for (DailyFeeding dailyFeeding : dailyFeedings) {
                        if (dailyFeeding.timeProperty().get().equals(time)) {
                            dailyFeeding.setFoodDispensed("\uD83D\uDFE8"); // yellow
                        }
                    }
                    setState(State.OPEN);
                    int currentCapacity = foodCapacityProperty().get();
                    foodCapacityProperty().set(Math.max(0, currentCapacity - 10));
                    scheduler.schedule(() -> Platform.runLater(() -> {
                        for (DailyFeeding dailyFeeding : dailyFeedings) {
                            if (dailyFeeding.timeProperty().get().equals(time)) {
                                dailyFeeding.setFoodDispensed("\uD83D\uDFE9"); // green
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

    public void scheduleIntervalFeeding(String start, String end, String intervalMinutes) {
        LocalTime startTime = LocalTime.parse(start);
        LocalTime endTime = LocalTime.parse(end);
        long interval = Long.parseLong(intervalMinutes);

        int feedingsCount = countFeedings(startTime, endTime, interval);

        Runnable dailyTask = () -> {
            Platform.runLater(() -> {
                for (IntervalFeeding f : intervalFeedings) {
                    if (f.startProperty().get().equals(start)
                            && f.endProperty().get().equals(end)
                            && f.intervalProperty().get().equals(intervalMinutes)) {
                        StringBuilder initialSquares = new StringBuilder();
                        for (int i = 0; i < feedingsCount; i++) {
                            initialSquares.append("\uD83D\uDFE5"); // red
                            if (i < feedingsCount - 1) initialSquares.append(" ");
                        }
                        f.setFoodDispensed(initialSquares.toString());
                    }
                }
            });

            LocalTime feedingTime = startTime;
            for (int feedingIndex = 0; feedingIndex < feedingsCount; feedingIndex++) {
                long delay = Duration.between(LocalTime.now(), feedingTime).toMillis();
                if (delay < 0) delay += TimeUnit.DAYS.toMillis(1);

                final int currentIndex = feedingIndex - 1;
                Runnable feedAction = () -> {
                    if (stateProperty().get() == State.ACTIVE && intervalFeedingEnabled.get()) {
                        for (IntervalFeeding intervalFeeding : intervalFeedings) {
                            if (intervalFeeding.startProperty().get().equals(start)
                                    && intervalFeeding.endProperty().get().equals(end)
                                    && intervalFeeding.intervalProperty().get().equals(intervalMinutes)) {
                                String[] squares = intervalFeeding.foodDispensedProperty().get().split(" ");
                                if (currentIndex < squares.length) {
                                    squares[currentIndex] = "\uD83D\uDFE8"; // yellow
                                    intervalFeeding.setFoodDispensed(String.join(" ", squares));
                                }
                            }
                        }
                        setState(State.OPEN);
                        int currentCapacity = foodCapacityProperty().get();
                        foodCapacityProperty().set(Math.max(0, currentCapacity - 10));
                        scheduler.schedule(() -> Platform.runLater(() -> {
                            for (IntervalFeeding intervalFeeding : intervalFeedings) {
                                if (intervalFeeding.startProperty().get().equals(start)
                                        && intervalFeeding.endProperty().get().equals(end)
                                        && intervalFeeding.intervalProperty().get().equals(intervalMinutes)) {
                                    String[] squares2 = intervalFeeding.foodDispensedProperty().get().split(" ");
                                    if (currentIndex < squares2.length) {
                                        squares2[currentIndex] = "\uD83D\uDFE9"; // green
                                        intervalFeeding.setFoodDispensed(String.join(" ", squares2));
                                    }
                                }
                            }
                            setState(State.ACTIVE);
                        }), 1, TimeUnit.SECONDS);
                    } else {
                        logger.info("Interval feeding is disabled or feeder is not active, skipping.");
                    }
                };

                if (delay <= 0) {
                    scheduler.schedule(() -> Platform.runLater(feedAction), 50, TimeUnit.MILLISECONDS);
                } else {
                    scheduler.schedule(() -> Platform.runLater(feedAction), delay, TimeUnit.MILLISECONDS);
                }
                feedingTime = feedingTime.plusMinutes(interval);
            }
        };

        long initialDelay = Duration.between(LocalTime.now(), startTime).toMillis();
        if (initialDelay < 0) {
            initialDelay += TimeUnit.DAYS.toMillis(1);
        }
        scheduler.scheduleAtFixedRate(dailyTask, initialDelay, TimeUnit.DAYS.toMillis(1), TimeUnit.MILLISECONDS);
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
