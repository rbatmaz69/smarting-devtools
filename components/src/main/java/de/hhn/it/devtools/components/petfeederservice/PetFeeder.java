package de.hhn.it.devtools.components.petfeederservice;

import de.hhn.it.devtools.apis.petfeederservice.State;

/**
 * Context class for the PetFeeder state machine.
 */
public class PetFeeder {
  private FeederState feederState;

  public PetFeeder(FeederState initialState) {
    this.feederState = initialState;
  }

  public void setFeederState(FeederState state) {
    this.feederState = state;
  }

  public State getState() {
    return feederState.getState();
  }

  public void switchOn() {
    feederState.onSwitchOn();
  }

  public void switchOff() {
    feederState.onSwitchOff();
  }

  public void dispenseFood(int amount) {
    feederState.onDispenseFood(amount);
  }

  public void clean() {
    feederState.onClean();
  }
}