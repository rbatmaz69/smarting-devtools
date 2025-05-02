package de.hhn.it.devtools.apis.petfeederservice;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;

/**
 * Admin interface to manage the Pet Feeder service.
 */
public interface AdminPetFeederService {

    /**
     * Adds a new Pet Feeder to the service.
     * @param configuration configuration of the new pet feeder
     * @return id of the added Pet Feeder
     * @throws IllegalParameterException if the configuration is incomplete
     * @throws NullPointerException if the configuration is a null reference
     */
    int addPetFeeder(PetFeederConfiguration configuration) throws IllegalParameterException;

    /**
     * Removes a Pet Feeder from the service.
     *
     * @param feederId id of the pet feeder to be removed
     * @throws IllegalParameterException if the id of the pet feeder does not exist
     */
    void removePetFeeder(int feederId) throws IllegalParameterException;

    /**
     * Loads persisted data into the service.
     *
     * @param state ServiceState object containing persisted state information
     * @throws IllegalStateException if the state object is incomplete or wrong
     * @throws NullPointerException if the state object is a null reference
     */
    void loadState(State state) throws IllegalStateException, NullPointerException;
}