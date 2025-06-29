package de.hhn.it.devtools.components.petfeederservice.feederstates;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.State;
import de.hhn.it.devtools.components.petfeederservice.FeederState;
import de.hhn.it.devtools.components.petfeederservice.PetFeeder;

/**
 * State when the PetFeeder is cleaning itself.
 */
public class CleaningState extends FeederState {
    private static final long CLEANING_TIME_MILLIS = 3000;

    private boolean dispensePending = false;
    private int pendingAmount = 0;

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
            if (dispensePending) {
                try {
                    feeder.dispenseFood(pendingAmount);
                } catch (IllegalParameterException e) {
                    throw new RuntimeException(e);
                }
            }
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
    public int onDispenseFood(int amount) {
        System.out.println("Feeder is cleaning, dispensing food once it is done cleaning.");
        this.dispensePending = true;
        this.pendingAmount = amount;
        return 0;
    }

    @Override
    public void onClean() throws IllegalStateException {
        throw new IllegalStateException("Feeder is already cleaning.");
    }
}