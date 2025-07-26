package de.hhn.it.devtools.components.petfeederservice.junit;

import de.hhn.it.devtools.apis.petfeederservice.FeedingInterval;
import de.hhn.it.devtools.apis.petfeederservice.PetFeederListener;
import de.hhn.it.devtools.apis.petfeederservice.State;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class DummyCallback implements PetFeederListener {

    /**
     * Informs the listener that the state of the pet feeder has changed.
     *
     * @param state new state of the petFeeder
     */
    @Override
    public void newState(State state) {

    }

    /**
     * Informs the listener that the feed count has changed.
     *
     * @param value current value of the feed count
     */
    @Override
    public void newFeedCount(int value) {

    }

    /**
     * Informs the listener that the feeding schedule has been updated.
     *
     * @param feedingTimes the list containing feedingTimes
     */
    @Override
    public void newFeedingTimes(List<LocalTime> feedingTimes) {

    }

    /**
     * Informs the listener that the feeding intervals has been updated.
     *
     * @param feedingInterval new feedingInterval of the petFeeder.
     */
    @Override
    public void newInterval(FeedingInterval feedingInterval) {

    }

    /**
     * Informs the listener that the fill level of food has changed.
     *
     * @param fillLevel new fillLevel of the petFeeder
     */
    @Override
    public void newFillLevel(int fillLevel) {

    }

    /**
     * Informs the listener that a feeding event has occurred.
     *
     * @param feederId the UUID of the feeder
     * @param time     the time of the feeding event
     * @param amount   the amount of food dispensed
     */
    @Override
    public void feedingEvent(UUID feederId, LocalTime time, int amount) {

    }
}
