
package petfeeder;

import de.hhn.it.devtools.apis.examples.coffeemakerservice.TestRecipe;
import de.hhn.it.devtools.apis.petfeederservice.PetFeederConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Assertions;

class TestConfiguration {

  @Test
  @DisplayName("Throw NullPointerException when location is null")
  void testConstructorThrowsExceptionForNullLocation() {
    Assertions.assertThrows(
        NullPointerException.class,
        () -> new PetFeederConfiguration(null, "FeederName", 1, 0),
        "Expected NullPointerException for null location"
    );
  }

  @Test
  @DisplayName("Throw NullPointerException when name is null")
  void testConstructorThrowsExceptionForNullName() {
    Assertions.assertThrows(
        NullPointerException.class,
        () -> new PetFeederConfiguration("Location", null, 1, 0),
        "Expected NullPointerException for null name"
    );
  }

  @Test
  @DisplayName("Throw IllegalArgumentException when location is empty")
  void testConstructorThrowsExceptionForEmptyLocation() {
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> new PetFeederConfiguration("   ", "FeederName", 1, 0),
        "Expected IllegalArgumentException for empty location"
    );
  }

  @Test
  @DisplayName("Throw IllegalArgumentException when name is empty")
  void testConstructorThrowsExceptionForEmptyName() {
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> new PetFeederConfiguration("Location", "   ", 1, 0),
        "Expected IllegalArgumentException for empty name"
    );
  }
  @Test
  @DisplayName("Create PetFeederConfiguration with invalid id")
  void testCreateConfigurationWithInvalidId() {
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> new PetFeederConfiguration("Location", "FeederName", -1, 0),
        "Expected IllegalArgumentException for invalid id"
    );
  }

  @Test
  @DisplayName("Create PetFeederConfiguration with invalid feedCount")
  void testCreateConfigurationWithInvalidFeedCount() {
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> new PetFeederConfiguration("Location", "FeederName", 1, -1),
        "Expected IllegalArgumentException for invalid feedCount"
    );
  }
  @Test
  @DisplayName("Throw IllegalArgumentException when withId is called with invalid id")
  void testWithIdThrowsExceptionForInvalidId() {
    PetFeederConfiguration config = new PetFeederConfiguration("Location", "FeederName", 1, 0);
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> config.withId(-1),
        "Expected IllegalArgumentException for invalid id"
    );
  }

  @Test
  @DisplayName("Throw IllegalArgumentException when withFeedCount is called with invalid feedCount")
  void testWithFeedCountThrowsExceptionForInvalidFeedCount() {
    PetFeederConfiguration config = new PetFeederConfiguration("Location", "FeederName", 1, 0);
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> config.withFeedCount(-1),
        "Expected IllegalArgumentException for invalid feedCount"
    );
  }

}
