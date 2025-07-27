package de.hhn.it.devtools.apis.petfeederservice;

import java.util.List;

public interface PetFeederUserListener {

    /**
     * Called when the PetFeeder list has changed, e.g., when a new PetFeeder is added or removed.
     *
     * @param configurations the updated list of PetFeeder configurations
     */
    void onPetFeederListChanged(List<PetFeederConfiguration> configurations);

}
