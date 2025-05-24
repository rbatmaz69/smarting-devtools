package de.hhn.it.devtools.components.petfeederservice;

import de.hhn.it.devtools.apis.petfeederservice.State;
import de.hhn.it.devtools.components.petfeederservice.PetFeeder;

/**
 * Abstract base class for all PetFeeder states.
 */
public abstract class FeederState {
    protected PetFeeder feeder;
    protected State state;

    public FeederState(PetFeeder feeder) {
        this.feeder = feeder;
    }

    public State getState() {
        return state;
    }

    public abstract void onSwitchOn() throws IllegalStateException;

    public abstract void onSwitchOff() throws IllegalStateException;

    public abstract void onDispenseFood(int amount) throws IllegalStateException;

    public abstract void onClean() throws IllegalStateException;
}