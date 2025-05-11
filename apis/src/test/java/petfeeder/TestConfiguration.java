
package petfeeder;


import de.hhn.it.devtools.apis.petfeederservice.PetFeederConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Assertions;

import java.util.UUID;

class TestConfiguration {

  @Test
  @DisplayName("Throw NullPointerException when location is null")
  void testConstructorThrowsExceptionForNullLocation() {
    UUID uuid = UUID.randomUUID();
    Assertions.assertThrows(
        NullPointerException.class,
        () -> new PetFeederConfiguration(null, "FeederName", uuid, 0),
        "Expected NullPointerException for null location"
    );
  }

  @Test
  @DisplayName("Throw NullPointerException when name is null")
  void testConstructorThrowsExceptionForNullName() {
    UUID uuid = UUID.randomUUID();
    Assertions.assertThrows(
        NullPointerException.class,
        () -> new PetFeederConfiguration("Location", null, uuid, 0),
        "Expected NullPointerException for null name"
    );
  }

  @Test
  @DisplayName("Throw IllegalArgumentException when location is empty")
  void testConstructorThrowsExceptionForEmptyLocation() {
    UUID uuid = UUID.randomUUID();
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> new PetFeederConfiguration("   ", "FeederName", uuid, 0),
        "Expected IllegalArgumentException for empty location"
    );
  }

  @Test
  @DisplayName("Throw IllegalArgumentException when name is empty")
  void testConstructorThrowsExceptionForEmptyName() {
    UUID uuid = UUID.randomUUID();
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> new PetFeederConfiguration("Location", "   ", uuid, 0),
        "Expected IllegalArgumentException for empty name"
    );
  }
  @Test
  @DisplayName("Create PetFeederConfiguration with invalid id")
  void testCreateConfigurationWithInvalidId() {
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> new PetFeederConfiguration("Location", "FeederName", null, 0),
        "Expected IllegalArgumentException for invalid id"
    );
  }

  @Test
  @DisplayName("Create PetFeederConfiguration with invalid feedCount")
  void testCreateConfigurationWithInvalidFeedCount() {
    UUID uuid = UUID.randomUUID();
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> new PetFeederConfiguration("Location", "FeederName", uuid, -1),
        "Expected IllegalArgumentException for invalid feedCount"
    );
  }
  @Test
  @DisplayName("Throw IllegalArgumentException when withId is called with null")
  void testWithIdThrowsExceptionForNull() {
    PetFeederConfiguration config = new PetFeederConfiguration("Location", "FeederName");
    Assertions.assertThrows(
         IllegalArgumentException.class,
            () -> config.withId(null),
            "Expected NullPointerException for null id"
      );
    }

  @Test
  @DisplayName("Throw IllegalArgumentException when withFeedCount is called with invalid feedCount")
  void testWithFeedCountThrowsExceptionForInvalidFeedCount() {
    UUID uuid = UUID.randomUUID();
    PetFeederConfiguration config = new PetFeederConfiguration("Location", "FeederName", uuid, 0);
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> config.withFeedCount(-1),
        "Expected IllegalArgumentException for invalid feedCount"
    );
  }
    @Test
    @DisplayName("Create PetFeederConfiguration with valid parameters")
    void testCreateConfigurationWithValidParameters() {
        UUID uuid = UUID.randomUUID();
        PetFeederConfiguration config = new PetFeederConfiguration("Location", "FeederName", uuid , 0);
        Assertions.assertEquals("Location", config.location());
        Assertions.assertEquals("FeederName", config.name());
        Assertions.assertEquals(uuid, config.id());
        Assertions.assertEquals(0, config.feedCount());
    }
    @Test
    @DisplayName("Create PetFeederConfiguration with default id and feedCount")
    void testCreateConfigurationWithDefaultIdAndFeedCount() {
        PetFeederConfiguration config = new PetFeederConfiguration("Location", "FeederName");
        Assertions.assertEquals("Location", config.location());
        Assertions.assertEquals("FeederName", config.name());
        Assertions.assertNotNull(config.id());
        Assertions.assertEquals(0, config.feedCount());
    }
    @Test
    @DisplayName("Create PetFeederConfiguration with updated id")
    void testWithIdUpdatesId() {
        UUID oldId = UUID.randomUUID();
        UUID newId = UUID.randomUUID();
        PetFeederConfiguration config = new PetFeederConfiguration("Location", "FeederName", oldId, 0);
        PetFeederConfiguration updatedConfig = config.withId(newId);
        Assertions.assertEquals(newId, updatedConfig.id());
        Assertions.assertEquals("Location", updatedConfig.location());
        Assertions.assertEquals("FeederName", updatedConfig.name());
        Assertions.assertEquals(0, updatedConfig.feedCount());
    }
    @Test
    @DisplayName("Create PetFeederConfiguration with updated feedCount")
    void testWithFeedCountUpdatesFeedCount() {
        UUID uuid = UUID.randomUUID();
        PetFeederConfiguration config = new PetFeederConfiguration("Location", "FeederName", uuid, 0);
        PetFeederConfiguration updatedConfig = config.withFeedCount(5);
        Assertions.assertEquals(5, updatedConfig.feedCount());
        Assertions.assertEquals("Location", updatedConfig.location());
        Assertions.assertEquals("FeederName", updatedConfig.name());
        Assertions.assertEquals(uuid, updatedConfig.id());
    }
}
