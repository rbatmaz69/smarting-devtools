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
    SCHEDULING,
    /**
     * The PetFeeder is currently dispensing food and the door is open.
     */
    OPEN,
    /**
     * The PetFeeder finished dispensing the food and closed the door.
     */
    CLOSED,
    /**
     * The PetFeeder is in an error state
     */
    ERROR
}
