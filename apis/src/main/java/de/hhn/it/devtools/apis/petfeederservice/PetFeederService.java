package de.hhn.it.devtools.apis.petfeederservice;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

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
    PetFeederConfiguration getPetFeeder(UUID id) throws IllegalParameterException;

    /**
     * Adds a listener to get updates on the state of the pet feeder.
     *
     * @param id       id of the pet feeder
     * @param listener object implementing the listener interface
     * @throws IllegalParameterException if the id does not exist or the listener is null
     */
    void addCallback(UUID id, PetFeederListener listener) throws IllegalParameterException;

    /**
     * Removes a listener.
     *
     * @param id       id of the pet feeder
     * @param listener listener to be removed
     * @throws IllegalParameterException if the id is invalid or the listener is null
     */
    void removeCallback(UUID id, PetFeederListener listener) throws IllegalParameterException;

    /**
     * Switches the pet feeder on.
     *
     * @param id id of the pet feeder
     * @throws IllegalParameterException if the id does not exist
     * @throws IllegalStateException     if the pet feeder is already switched on
     */
    void switchOn(UUID id) throws IllegalParameterException, IllegalStateException;

    /**
     * Switches the pet feeder off.
     *
     * @param id id of the pet feeder
     * @throws IllegalParameterException if the id does not exist
     * @throws IllegalStateException     if the pet feeder is already switched off
     */
    void switchOff(UUID id) throws IllegalParameterException, IllegalStateException;

    /**
     * Fills the pet feeder with food.
     *
     * @param id id of the pet feeder
     * @param amount amount of food to refill
     * @throws IllegalParameterException if the id does not exist
     * @throws IllegalStateException     if the pet feeder is not in a state that allows refilling
     */
    void refill(UUID id, int amount) throws IllegalParameterException, IllegalStateException;

    /**
     * Cleans the pet feeder.
     *
     * @param id id of the pet feeder
     * @throws IllegalParameterException if the id does not exist
     * @throws IllegalStateException     if the pet feeder is not in a state that allows cleaning
     */
    void clean(UUID id) throws IllegalParameterException, IllegalStateException;

    /**
     * Dispenses food for the pet.
     *
     * @param id        id of the pet feeder
     * @param amount    amount of food to dispense
     * @param foodType  the type of food to dispense
     * @throws IllegalParameterException if the id does not exist or the amount is invalid
     * @throws IllegalStateException     if the feeder cannot dispense food now
     */
    void dispenseFood(UUID id, int amount, FoodType foodType) throws IllegalParameterException, IllegalStateException;

    /**
     * Schedules a feeding at a specific time, which will occur daily.
     *
     * @param id            id of the pet feeder
     * @param feedingTime   feedingTime to be scheduled
     * @param amount        amount of food to dispense
     * @param foodType      food type to dispense
     * @throws IllegalParameterException if the id does not exist or the amount is invalid
     * @throws IllegalStateException     if the feeder cannot dispense food now
     */
    void scheduleFeeding(UUID id, LocalTime feedingTime, int amount, FoodType foodType)
            throws IllegalParameterException, IllegalStateException;

    /**
     * Deletes a feeding.
     *
     * @param id     id of the pet feeder
     * @param feedingTime   feedingTime to be deleted
     * @throws IllegalParameterException if the id does not exist or the time is invalid
     */
    void deleteFeeding(UUID id, LocalTime feedingTime) throws IllegalParameterException;

    /**
     * Schedules a feeding intervals, which will occur daily.
     *
     * @param id            id of the pet feeder
     * @param intervalStart start of the feeding intervals
     * @param intervalStop  stop of the feeding intervals
     * @param duration      duration between each feeding time in the intervals
     * @param amount        amount of food to dispense
     * @param foodType      food type to dispense
     * @throws IllegalParameterException if the id does not exist or the amount is invalid
     * @throws IllegalStateException     if the feeder cannot dispense food now
     */

    void scheduleFeedingInterval(UUID id, LocalTime intervalStart, LocalTime intervalStop, Duration duration,
                                 int amount, FoodType foodType)
            throws IllegalParameterException, IllegalStateException;

    /**
     * Deletes a feeding intervals.
     *
     * @param id id of the pet feeder
     * @throws IllegalParameterException if the id does not exist
     */
    void deleteFeedingInterval(UUID id) throws IllegalParameterException;

    /**
     * Deletes a pet feeder.
     *
     * @param feederId id of the pet feeder to be deleted
     * @throws IllegalParameterException if the id does not exist is invalid
     */
    void deletePetFeeder(UUID feederId) throws IllegalParameterException;

    /**
     * Returns the current state of the pet feeder.
     *
     * @param id id of the pet feeder
     * @return current state of the pet feeder
     * @throws IllegalParameterException if the id does not exist
     */
    State getState(UUID id) throws IllegalParameterException;
}