package de.hhn.it.devtools.components.petfeederservice.feederstates;

import de.hhn.it.devtools.apis.petfeederservice.State;
import de.hhn.it.devtools.components.petfeederservice.FeederState;
import de.hhn.it.devtools.components.petfeederservice.PetFeeder;

/**
 * State when the PetFeeder is in an error state.
 */
public class ErrorState extends FeederState {

    public ErrorState(PetFeeder feeder) {
        super(feeder);
        state = State.ERROR;
    }

    @Override
    public void onSwitchOn() throws IllegalStateException {
        throw new IllegalStateException("Feeder is in an error state.");
    }

    @Override
    public void onSwitchOff() throws IllegalStateException {
        feeder.setFeederState(new SwitchOffState(feeder));
    }

    @Override
    public void onDispenseFood(int amount) throws IllegalStateException {
        throw new IllegalStateException("Feeder is in an error state.");
    }

    @Override
    public void onClean() throws IllegalStateException {
        throw new IllegalStateException("Feeder is in an error state.");
    }
}