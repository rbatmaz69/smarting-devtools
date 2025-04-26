package de.hhn.it.devtools.apis.petfeederservice;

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
}