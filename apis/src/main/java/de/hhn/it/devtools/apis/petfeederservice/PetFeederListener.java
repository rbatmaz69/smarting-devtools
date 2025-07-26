package de.hhn.it.devtools.apis.petfeederservice;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/**
 * Callback to notify observers about a state change of a pet feeder.
 */
public interface PetFeederListener {

    /**
     * Informs the listener that the state of the pet feeder has changed.
     *
     * @param state new state of the petFeeder
     */
    void newState(State state);

    /**
     * Informs the listener that the feed count has changed.
     *
     * @param value current value of the feed count
     */
    void newFeedCount(int value);

    /**
     * Informs the listener that the feeding schedule has been updated.
     *
     * @param feedingTimes the list containing feedingTimes
     */
    void newFeedingTimes(List<LocalTime> feedingTimes);

    /**
     * Informs the listener that the feeding intervals has been updated.
     *
     * @param feedingInterval new feedingInterval of the petFeeder.
     */
    void newInterval(FeedingInterval feedingInterval);

    /**
     * Informs the listener that the fill level of food has changed.
     *
     * @param fillLevel new fillLevel of the petFeeder
     */
    void newFillLevel(int fillLevel);

    /**
     * Informs the listener that a feeding event has occurred.
     *
     * @param feederId the UUID of the feeder
     * @param time the time of the feeding event
     * @param amount the amount of food dispensed
     */
    void feedingEvent(UUID feederId, LocalTime time, int amount);
}