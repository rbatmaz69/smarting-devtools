package de.hhn.it.devtools.apis.petfeederservice;

/**
 * Enum to represent the different states a pet feeder can be in.
 */
public enum State {
    /**
     * The PetFeeder is switched off.
     */
    INACTIVE,
    /**
     * The PetFeeder is switched on.
     */
    ACTIVE,
    /**
     * The PetFeeder is currently in the process of being configured.
     */
    SCHEDULED,
    /**
     * The PetFeeder is currently dispensing food.
     */
    DISPENSING,
    /**
     * The PetFeeder finished dispensing the food.
     */
    COMPLETED,
    /**
     * The PetFeeder is in an error state
     */
    ERROR
}
