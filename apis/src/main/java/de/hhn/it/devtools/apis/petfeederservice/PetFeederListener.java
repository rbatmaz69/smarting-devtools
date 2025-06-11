package de.hhn.it.devtools.apis.petfeederservice;



import java.time.LocalTime;
import java.util.Map;
import java.util.UUID;

/**
 * Callback to notify observers about a state change of a pet feeder.
 */
public interface PetFeederListener {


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
     * Informs the listener that the fill level of food has changed.
     *
     * @param fillLevel new fillLevel of the petFeeder
     */
    void newFillLevel(int fillLevel);

    void onStateChanged(State state);

    void feedingEvent(UUID feederId, LocalTime time, int amount);
}