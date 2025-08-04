package de.hhn.it.devtools.apis.plantcare;

/**
 * Represents the different types of care tips a plant can have.
 * Each type encapsulates both the warning message and the corresponding care tip.
 */
public enum CareWarningType {
  TEMP_TOO_LOW("Temperature is too low.", "Move the plant to a warmer location."),
  TEMP_TOO_HIGH("Temperature is too high.", "Move the plant to a cooler location."),
  MOISTURE_TOO_LOW("Soil moisture is too low.", "Water the plant."),
  MOISTURE_TOO_HIGH("Soil moisture is too high.", "Soil is too moist. Avoid overwatering.");

  private final String warningMessage;
  private final String careTip;

  CareWarningType(String warningMessage, String careTip) {
    this.warningMessage = warningMessage;
    this.careTip = careTip;
  }

  /**
   * @return The user-facing warning message (the problem).
   */
  public String getWarningMessage() {
    return warningMessage;
  }

  /**
   * @return The user-facing care tip (the solution).
   */
  public String getCareTip() {
    return careTip;
  }
}