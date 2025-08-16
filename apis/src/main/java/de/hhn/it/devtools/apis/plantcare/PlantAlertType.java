package de.hhn.it.devtools.apis.plantcare;

/**
 * Represents the different types of  alerts a plant can trigger.
 * Each type holds its specific user-facing message.
 */
public enum PlantAlertType {
  TOO_DRY("CRITICAL! Your plant is about to be dryer than a desert!"),
  DROWNING("CRITICAL! Did you plant your plant in the ocean?"),
  ICE_AGE("CRITICAL! Your plant is about to experience the ice age!"),
  CACTUS_MODE("Cactus Mode Activated – Water your plant before it revolts!"),
  TSUNAMI_TUESDAY("You’re drowning me! Not all plants are water lilies!");

  private final String message;

  PlantAlertType(String message) {
    this.message = message;
  }

  public String getMessage() {
    return message;
  }
}
