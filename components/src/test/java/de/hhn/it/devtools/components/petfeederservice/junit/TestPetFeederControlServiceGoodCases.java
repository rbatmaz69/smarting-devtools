package de.hhn.it.devtools.components.petfeederservice.junit;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.*;
import de.hhn.it.devtools.components.petfeederservice.PetFeederControllerService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class TestPetFeederControlServiceGoodCases {

  private static final Logger log = LoggerFactory.getLogger(TestPetFeederControlServiceGoodCases.class);

  @Test
  public void testAddAndRemovePetFeeder() throws IllegalParameterException {
    PetFeederControllerService service = new PetFeederControllerService();
    PetFeederConfiguration config = new PetFeederConfiguration("Location A", "Feeder A");
    PetFeederConfiguration config2 = new PetFeederConfiguration("Location B", "Feeder B");
    PetFeederConfiguration config3 = new PetFeederConfiguration("Location C", "Feeder C");

    service.addPetFeeder(config);
    service.addPetFeeder(config2);
    service.addPetFeeder(config3);

    List<PetFeederConfiguration> feeders = service.getPetFeeders();

    // Check if the feeders were added correctly
    Assertions.assertEquals(3, feeders.size());
    Assertions.assertTrue(service.getPetFeeders().contains(config));
    Assertions.assertTrue(service.getPetFeeders().contains(config2));
    Assertions.assertTrue(service.getPetFeeders().contains(config3));

    // Check if the configurations are removed correctly
    service.removePetFeeder(config.id());
    Assertions.assertFalse(service.getPetFeeders().contains(config));
    Assertions.assertEquals(2, service.getPetFeeders().size());

    service.removePetFeeder(config2.id());
    Assertions.assertFalse(service.getPetFeeders().contains(config2));
    Assertions.assertEquals(1, service.getPetFeeders().size());

    service.removePetFeeder(config3.id());
    Assertions.assertTrue(service.getPetFeeders().isEmpty());
  }

  @Test
  public void testGetPetFeeder() throws IllegalParameterException {
    PetFeederControllerService service = new PetFeederControllerService();
    PetFeederConfiguration config = new PetFeederConfiguration("Location A", "Feeder A");
    service.addPetFeeder(config);

    List<PetFeederConfiguration> feeders = service.getPetFeeders();
    Assertions.assertEquals(1, feeders.size());

    PetFeederConfiguration retrievedFeeder = service.getPetFeeder(config.id());

    Assertions.assertNotNull(retrievedFeeder);
    Assertions.assertEquals(config.id(), retrievedFeeder.id());
    Assertions.assertEquals(config.location(), retrievedFeeder.location());
    Assertions.assertEquals(config.name(), retrievedFeeder.name());
  }


  @Test
  public void testPetFeederServiceState() throws IllegalParameterException {
    PetFeederControllerService service = new PetFeederControllerService();
    PetFeederConfiguration config = new PetFeederConfiguration("Location a", "Feeder a");
    PetFeederConfiguration config2 = new PetFeederConfiguration("Location b", "Feeder b");
    service.addPetFeeder(config);
    service.addPetFeeder(config2);

    ServiceState state = service.getStateForSave();

    // Check if the state is not null and contains both feeders
    Assertions.assertNotNull(state);
    Assertions.assertEquals(2, state.getPetFeederConfigurationList().size());

    // Check if both feeders are present in the state
    Assertions.assertTrue(state.getPetFeederConfigurationList().stream()
        .anyMatch(feeder -> feeder.id().equals(config.id())));

    Assertions.assertTrue(state.getPetFeederConfigurationList().stream()
              .anyMatch(feeder -> feeder.id().equals(config2.id())));

    // Load the state back into a new service instance
    PetFeederControllerService newService = new PetFeederControllerService();
    newService.loadState(state);
    List<PetFeederConfiguration> loadedFeeders = newService.getPetFeeders();

    // Check if the loaded feeders match the original configurations
    Assertions.assertEquals(2, loadedFeeders.size());
    Assertions.assertTrue(loadedFeeders.stream()
        .anyMatch(feeder -> feeder.id().equals(config.id())));

  }

  @Test
  public void testListener() {
    PetFeederControllerService service = new PetFeederControllerService();

    PetFeederUserListener userListener = configurations -> log.info("Pet feeder list changed: {}", configurations);
    service.addUserListener(userListener);

    // Check if the listener was added successfully
    Assertions.assertEquals(1, service.getUserListeners().size());
    Assertions.assertTrue(service.getUserListeners().contains(userListener));

    // Remove the listener and check if it was removed successfully
    service.removeUserListener(userListener);
    Assertions.assertTrue(service.getUserListeners().isEmpty());
    Assertions.assertFalse(service.getUserListeners().contains(userListener));
  }
}