package de.hhn.it.devtools.components.petfeederservice.feederstates;

import de.hhn.it.devtools.apis.petfeederservice.State;
import de.hhn.it.devtools.components.petfeederservice.FeederState;
import de.hhn.it.devtools.components.petfeederservice.PetFeeder;

/**
 * State when the PetFeeder is ready to dispense food.
 */
public class ReadyState extends FeederState {

    public ReadyState(PetFeeder feeder) {
        super(feeder);
        state = State.ACTIVE;
    }

    @Override
    public void onSwitchOn() throws IllegalStateException {
        throw new IllegalStateException("Feeder is already switched on.");
    }

    @Override
    public void onSwitchOff() throws IllegalStateException {
        feeder.setFeederState(new SwitchOffState(feeder));
    }

    @Override
    public int onDispenseFood(int amount) throws IllegalStateException {
        feeder.setFeederState(new DispensingState(feeder, amount));
        return amount;
    }

    @Override
    public void onClean() throws IllegalStateException {
        feeder.setFeederState(new CleaningState(feeder));
    }
}