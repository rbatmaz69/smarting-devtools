package de.hhn.it.devtools.components.petfeederservice.feederstates;

import de.hhn.it.devtools.apis.petfeederservice.State;
import de.hhn.it.devtools.components.petfeederservice.FeederState;
import de.hhn.it.devtools.components.petfeederservice.PetFeeder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * State when the PetFeeder is switched off.
 */
public class SwitchOffState extends FeederState {
    private static final Logger logger = LoggerFactory.getLogger(SwitchOffState.class);

    public SwitchOffState(PetFeeder feeder) {
        super(feeder);
        state = State.INACTIVE;
    }

    @Override
    public void onSwitchOn() throws IllegalStateException {
        logger.info("Switching feeder on.");
        feeder.setFeederState(new ReadyState(feeder));
    }

    @Override
    public void onSwitchOff() throws IllegalStateException {
        logger.warn("Feeder is already switched off.");
        throw new IllegalStateException("Feeder is already switched off.");
    }

    @Override
    public void onDispenseFood(int amount) throws IllegalStateException {
        logger.warn("Cannot dispense food. Feeder is switched off.");
        throw new IllegalStateException("Please switch on the feeder first.");
    }

    @Override
    public void onClean() throws IllegalStateException {
        logger.warn("Cannot clean. Feeder is switched off.");
        throw new IllegalStateException("Please switch on the feeder first.");
    }
}