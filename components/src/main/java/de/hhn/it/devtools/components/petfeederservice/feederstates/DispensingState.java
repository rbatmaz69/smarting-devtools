package de.hhn.it.devtools.components.petfeederservice.feederstates;

import de.hhn.it.devtools.apis.petfeederservice.State;
import de.hhn.it.devtools.components.petfeederservice.FeederState;
import de.hhn.it.devtools.components.petfeederservice.PetFeeder;

/**
 * State when the PetFeeder is dispensing food.
 */
public class DispensingState extends FeederState {
    private static final long DISPENSING_TIME_MILLIS = 2000;

    public DispensingState(PetFeeder feeder, int amount) {
        super(feeder);
        state = State.OPEN;
        startDispensing(amount);
    }

    private void startDispensing(int amount) {
        new Thread(() -> {
            try {
                Thread.sleep(DISPENSING_TIME_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            feeder.setFeederState(new ReadyState(feeder));
        }).start();
    }

    @Override
    public void onSwitchOn() throws IllegalStateException {
        throw new IllegalStateException("Feeder is currently dispensing food.");
    }

    @Override
    public void onSwitchOff() throws IllegalStateException {
        throw new IllegalStateException("Feeder is currently dispensing food.");
    }

    @Override
    public void onDispenseFood(int amount) throws IllegalStateException {
        throw new IllegalStateException("Feeder is already dispensing food.");
    }

    @Override
    public void onClean() throws IllegalStateException {
        throw new IllegalStateException("Feeder is currently dispensing food.");
    }
}