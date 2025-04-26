package de.hhn.it.devtools.apis.petfeederservice;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import java.util.List;

/**
 * Interface to manage a collection of pet feeders.
 */
public interface PetFeederService {

    /**
     * Returns a list of registered pet feeders.
     *
     * @return List of registered pet feeders
     */
    List<PetFeederConfiguration> getPetFeeders();

    /**
     * Returns the configuration of the pet feeder with the given id.
     *
     * @param id id of the pet feeder
     * @return configuration of the pet feeder
     * @throws IllegalParameterException if the id does not exist
     */
    PetFeederConfiguration getPetFeeder(int id) throws IllegalParameterException;

    /**
     * Adds a listener to get updates on the state of the pet feeder.
     *
     * @param id       id of the pet feeder
     * @param listener object implementing the listener interface
     * @throws IllegalParameterException if the id does not exist or the listener is null
     */
    void addCallback(int id, PetFeederListener listener) throws IllegalParameterException;

    /**
     * Removes a listener.
     *
     * @param id       id of the pet feeder
     * @param listener listener to be removed
     * @throws IllegalParameterException if the id is invalid or the listener is null
     */
    void removeCallback(int id, PetFeederListener listener) throws IllegalParameterException;

    /**
     * Switches the pet feeder on.
     *
     * @param id id of the pet feeder
     * @throws IllegalParameterException if the id does not exist
     * @throws IllegalStateException     if the pet feeder is already switched on
     */
    void switchOn(int id) throws IllegalParameterException, IllegalStateException;

    /**
     * Switches the pet feeder off.
     *
     * @param id id of the pet feeder
     * @throws IllegalParameterException if the id does not exist
     * @throws IllegalStateException     if the pet feeder is already switched off
     */
    void switchOff(int id) throws IllegalParameterException, IllegalStateException;

    /**
     * Dispenses food for the pet.
     *
     * @param id        id of the pet feeder
     * @param amount    amount of food to dispense
     * @param foodtype  the type of food to dispense
     * @throws IllegalParameterException if the id does not exist or the amount is invalid
     * @throws IllegalStateException     if the feeder cannot dispense food now
     */
    void dispenseFood(int id, int amount, FoodType foodtype) throws IllegalParameterException, IllegalStateException;

    /**
     * Schedules a feeding at a specific time, which will occur daily.
     *
     * @param id        id of the pet feeder
     * @param hour      hour of feeding time
     * @param minute    minute of feeding time
     * @param amount    amount of food to dispense
     * @param foodtype  foodtpye to dispense
     * @throws IllegalParameterException if the id does not exist or the amount is invalid
     * @throws IllegalStateException     if the feeder cannot dispense food now
     */
    void scheduleFeeding(int id, int hour, int minute, int amount, FoodType foodtype)
            throws IllegalParameterException, IllegalStateException;

    /**
     * Deletes a feeding.
     *
     * @param id     id of the pet feeder
     * @param hour   hour of feeding time
     * @param minute minute of feeding time
     * @throws IllegalParameterException if the id does not exist or the time is invalid
     */
    void deleteFeeding(int id, int hour, int minute) throws IllegalParameterException;

    /**
     * Schedules a feeding interval, which will occur daily.
     *
     * @param id            id of the pet feeder
     * @param intervalStart start of the feeding interval
     * @param intervalStop  stop of the feeding interval
     * @param amount        amount of food to dispense
     * @param foodtype      foodtype to dispense
     * @throws IllegalParameterException if the id does not exist or the amount is invalid
     * @throws IllegalStateException     if the feeder cannot dispense food now
     */

    void scheduleFeedingInterval(int id, int intervalStart, int intervalStop, int amount, FoodType foodtype)
            throws IllegalParameterException, IllegalStateException;

    /**
     * Deletes a feeding interval.
     *
     * @param id id of the pet feeder
     * @throws IllegalParameterException if the id does not exist
     */
    void deleteFeedingInterval(int id) throws IllegalParameterException;

    /**
     * Returns the current state of the pet feeder.
     *
     * @param id id of the pet feeder
     * @return current state of the pet feeder
     * @throws IllegalParameterException if the id does not exist
     */
    State getState(int id) throws IllegalParameterException;
}