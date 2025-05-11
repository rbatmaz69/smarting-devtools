package petfeeder;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.*;

import java.util.List;

public class PetFeederServiceUsageDemo {
  private static final org.slf4j.Logger logger =
      org.slf4j.LoggerFactory.getLogger(PetFeederServiceUsageDemo.class);

  public static void main(String[] args) throws IllegalParameterException, InterruptedException {
    // Initialize the services (to be implemented)
    AdminPetFeederService adminPetFeederService = null;
    PetFeederService petFeederService = null;

    // Add pet feeders
    PetFeederConfiguration feeder1 = new PetFeederConfiguration("Living Room", "Feeder1", 1, 0);
    adminPetFeederService.addPetFeeder(feeder1);
    PetFeederConfiguration feeder2 = new PetFeederConfiguration("Kitchen", "Feeder2", 2, 0);
    adminPetFeederService.addPetFeeder(feeder2);

    // Retrieve and log all pet feeders
    List<PetFeederConfiguration> feeders = petFeederService.getPetFeeders();
    for (PetFeederConfiguration feeder : feeders) {
      logger.info("Registered Feeder: " + feeder);
    }

    // Switch on a feeder
    int feederId = feeders.get(0).id();
    logger.info("Switching on Feeder with ID: " + feederId);
    petFeederService.switchOn(feederId);

    // Schedule a feeding
    logger.info("Scheduling a feeding...");
    petFeederService.scheduleFeeding(feederId, 8, 30, 50, FoodType.DRY);

    logger.info("Scheduled feeding with Interval.");
    petFeederService.scheduleFeedingInterval(feederId, 8, 17, 50, FoodType.DRY);

    logger.info("Deleting scheduled feeding...");
    petFeederService.deleteFeeding(feederId, 8, 30);

    logger.info("Deleting scheduled feeding Intervall");
    petFeederService.deleteFeedingInterval(feederId);

    // Dispense food
    logger.info("Dispensing food...");
    petFeederService.dispenseFood(feederId, 50, FoodType.DRY);

    // Switch off the feeder
    logger.info("Switching off Feeder with ID: " + feederId);
    petFeederService.switchOff(feederId);

    // Retrieve and log the state of the feeder
    State state = petFeederService.getState(feederId);
    logger.info("Current state of Feeder: " + state);
  }
}