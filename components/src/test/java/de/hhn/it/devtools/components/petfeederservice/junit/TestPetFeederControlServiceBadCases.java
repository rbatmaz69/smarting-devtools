package de.hhn.it.devtools.components.petfeederservice.junit;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.PetFeederConfiguration;
import de.hhn.it.devtools.apis.petfeederservice.PetFeederUserListener;
import de.hhn.it.devtools.components.petfeederservice.PetFeederControllerService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

public class TestPetFeederControlServiceBadCases {

  private static final Logger log = LoggerFactory.getLogger(TestPetFeederControlServiceGoodCases.class);

  @Test
  public void testAddAndRemovePetFeederBadCases() throws IllegalParameterException {
    PetFeederControllerService service = new PetFeederControllerService();

    // Try to add a null PetFeederConfiguration
    Assertions.assertThrows(IllegalParameterException.class, () -> service.addPetFeeder(null));

    PetFeederConfiguration config = new PetFeederConfiguration("Location A", "Feeder A");
    PetFeederConfiguration config2 = new PetFeederConfiguration("Location B", "Feeder B");
    service.addPetFeeder(config);

    // Try to add a PetFeederConfiguration with the same ID
    Assertions.assertThrows(IllegalParameterException.class, () -> service.addPetFeeder(config));

    // Try to remove a feeder that does not exist
    Assertions.assertThrows(IllegalParameterException.class, () -> service.removePetFeeder(config2.id()));

    // Try to remove a null feeder ID
    Assertions.assertThrows(IllegalParameterException.class, () -> service.removePetFeeder(null));

    List<PetFeederConfiguration> feeders = service.getPetFeeders();

    Assertions.assertEquals(1, feeders.size());
  }

  @Test
  public void testGetPetFeedersBadCases() {
    PetFeederControllerService service = new PetFeederControllerService();

    List<PetFeederConfiguration> feeders = service.getPetFeeders();
    Assertions.assertTrue(feeders.isEmpty());

    // Try to get a feeder by an invalid ID
    Assertions.assertThrows(IllegalParameterException.class, () -> service.getPetFeeder(null));
    // Try to get a feeder by a non-existing ID
    Assertions.assertThrows(IllegalParameterException.class, () -> service.getPetFeeder(UUID.randomUUID()));
  }


  @Test
  public void testPetFeederServiceStateBadCases() {
    PetFeederControllerService service = new PetFeederControllerService();

    // Test loading state with null
    Assertions.assertThrows(NullPointerException.class, () -> service.loadState(null));
  }

  @Test
  public void testListener() {
    PetFeederControllerService service = new PetFeederControllerService();

    // Adding a null listener should throw an IllegalArgumentException
    Assertions.assertThrows(IllegalArgumentException.class, () -> service.addUserListener(null));

    // Create two listeners
    PetFeederUserListener userListener = petFeeders -> log.info("Pet feeders updated: {}", petFeeders);
    PetFeederUserListener userListener2 = petFeeders -> log.info("Another listener for pet feeders: {}", petFeeders);
    service.addUserListener(userListener);

    // Adding the same listener again should throw an IllegalArgumentException
    Assertions.assertThrows(IllegalArgumentException.class, () -> service.addUserListener(userListener));

    // Removing a listener that does not exist should throw an exception
    Assertions.assertThrows(IllegalArgumentException.class, () -> service.removeUserListener(userListener2));
    Assertions.assertTrue(service.getUserListeners().contains(userListener));

    // Removing a null listener should throw an IllegalArgumentException
    Assertions.assertThrows(IllegalArgumentException.class, () -> service.removeUserListener(null));
  }
}