package de.hhn.it.devtools.javafx.petfeeder.viewmodel;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.*;
import de.hhn.it.devtools.javafx.petfeeder.custom.DailyFeeding;
import de.hhn.it.devtools.javafx.petfeeder.custom.IntervalFeeding;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class PetFeederViewModel implements PetFeederListener {
    private static final org.slf4j.Logger logger =
            org.slf4j.LoggerFactory.getLogger(PetFeederViewModel.class);
    private final PetFeederConfiguration configuration;
    private PetFeederService service;

    private final StringProperty location;
    private final StringProperty name;
    private final ObjectProperty<FoodType> foodType;
    private final IntegerProperty foodCapacity;
    private final ObjectProperty<State> state;
    private final BooleanProperty dispenseNowButtonDisabled;
    private final ObservableList<DailyFeeding> dailyFeedings = FXCollections.observableArrayList();
    private final ObservableList<IntervalFeeding> intervalFeedings = FXCollections.observableArrayList();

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
      service.dispenseFood(configuration.id(), 1, configuration.foodType());
    }
    public void clean() throws IllegalParameterException {
      service.clean(configuration.id());
    }
}
