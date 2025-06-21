package de.hhn.it.devtools.components.petfeederservice.feederstates;

import de.hhn.it.devtools.apis.petfeederservice.State;
import de.hhn.it.devtools.components.petfeederservice.FeederState;
import de.hhn.it.devtools.components.petfeederservice.PetFeeder;

/**
 * State when the PetFeeder is cleaning itself.
 */
public class CleaningState extends FeederState {
    private static final long CLEANING_TIME_MILLIS = 3000;

    public CleaningState(PetFeeder feeder) {
        super(feeder);
        state = State.SCHEDULING;
        startCleaning();
    }

    private void startCleaning() {
        new Thread(() -> {
            try {
                Thread.sleep(CLEANING_TIME_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            feeder.setFeederState(new ReadyState(feeder));
        }).start();
    }

    @Override
    public void onSwitchOn() throws IllegalStateException {
        throw new IllegalStateException("Feeder is currently cleaning.");
    }

    @Override
    public void onSwitchOff() throws IllegalStateException {
        throw new IllegalStateException("Feeder is currently cleaning.");
    }

    @Override
    public void onDispenseFood(int amount) throws IllegalStateException {
        throw new IllegalStateException("Feeder is currently cleaning.");
    }

    @Override
    public void onClean() throws IllegalStateException {
        throw new IllegalStateException("Feeder is already cleaning.");
    }
}