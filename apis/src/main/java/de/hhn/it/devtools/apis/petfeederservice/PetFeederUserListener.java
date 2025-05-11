package de.hhn.it.devtools.apis.petfeederservice;

import java.util.UUID;

public interface PetFeederUserListener {
    /**
     * Called when a new PetFeeder is added to the system.
     *
     * @param newFeeder the newly added PetFeeder
     */
    void onPetFeederAdded(PetFeederConfiguration newFeeder);

    /**
     * Called when a PetFeeder is removed from the system.
     *
     * @param feederId the ID of the removed PetFeeder
     */
    void onPetFeederRemoved(UUID feederId);
}
