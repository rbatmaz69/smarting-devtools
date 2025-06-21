package de.hhn.it.devtools.apis.petfeederservice;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;

import java.util.UUID;

/**
 * Admin interface to manage the Pet Feeder service.
 */
public interface AdminPetFeederService {

    /**
     * Adds a new Pet Feeder to the service.
     *
     * @param configuration configuration of the new pet feeder
     * @throws IllegalParameterException if the configuration is incomplete
     *                                   return unique id of added pet feeder
     * @throws NullPointerException      if the configuration is a null reference
     */
    void addPetFeeder(PetFeederConfiguration configuration) throws IllegalParameterException;

    /**
     * Removes a Pet Feeder from the service.
     *
     * @param feederId id of the pet feeder to be removed
     * @throws IllegalParameterException if the id of the pet feeder does not exist
     */
    void removePetFeeder(UUID feederId) throws IllegalParameterException;

    /**
     * Returns a ServiceState object containing all data to be persisted.
     *
     * @return ServiceState object with the actual state of the service with regard to persistence
     */
    ServiceState getStateForSave();

    /**
     * Loads persisted data into the service.
     *
     * @param state ServiceState object containing persisted state information
     * @throws IllegalStateException if the state object is incomplete or wrong
     * @throws NullPointerException if the state object is a null reference
     */
    void loadState(ServiceState state) throws IllegalStateException, NullPointerException;
}