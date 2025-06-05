package de.hhn.it.devtools.apis.petfeederservice;


import de.hhn.it.devtools.components.petfeederservice.PetFeeder;
import java.time.LocalTime;
import java.util.Map;

/**
 * Callback to notify observers about a state change of a pet feeder.
 */
public interface PetFeederListener {

    /**
     * Informs the listener that the pet feeder has changed its state.
     *
     * @param state current state of the pet feeder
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
     * @param feedingTimes the map containing feedingTimes and their corresponding portion amount
     */
    void newSchedule(Map<LocalTime, Integer> feedingTimes);
    /**
     * Informs the listener that the feeding schedule has been updated.
     *
     * @param feedingInterval new feedingInterval of the petFeeder
     */
    void newInterval(Object[] feedingInterval);
    /**
     * Informs the listener that the fill level of food has changed.
     *
     * @param fillLevel new fillLevel of the petFeeder
     */
    void newFillLevel(int fillLevel);

    void onStateChanged(PetFeeder feeder);
}