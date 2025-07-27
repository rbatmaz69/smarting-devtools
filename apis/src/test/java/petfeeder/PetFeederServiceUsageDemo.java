package petfeeder;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.*;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class PetFeederServiceUsageDemo {
  private static final org.slf4j.Logger logger =
          org.slf4j.LoggerFactory.getLogger(PetFeederServiceUsageDemo.class);

  public static void main(String[] args) throws IllegalParameterException, InterruptedException {
    AdminPetFeederService adminPetFeederService = null;
    PetFeederService petFeederService = null;


    PetFeederConfiguration feeder1 = new PetFeederConfiguration("Living Room", "Feeder1");
    adminPetFeederService.addPetFeeder(feeder1);
    PetFeederConfiguration feeder2 = new PetFeederConfiguration("Kitchen", "Feeder2");
    adminPetFeederService.addPetFeeder(feeder2);

    // Retrieve and log all pet feeders
    List<PetFeederConfiguration> feeders = petFeederService.getPetFeeders();
    PetFeederConfiguration feederDescriptor = feeders.get(0);

    UUID feederId = feederDescriptor.id();
    logger.info("Registered Feeder: " + feederDescriptor);

    logger.info(">>> switch on");
    petFeederService.switchOn(feederId);
    feederDescriptor = petFeederService.getPetFeeder(feederId);
    logger.info("" + feederDescriptor);

    Thread.sleep(2000);

    logger.info(">>> schedule feeding");
    petFeederService.scheduleFeeding(feederId, LocalTime.of(8, 30), 50, FoodType.DRY);
    feederDescriptor = petFeederService.getPetFeeder(feederId);
    logger.info("" + feederDescriptor);

    Thread.sleep(2000);

    logger.info(">>> dispense food");
    petFeederService.dispenseFood(feederId, 50, FoodType.DRY);
    feederDescriptor = petFeederService.getPetFeeder(feederId);
    logger.info("" + feederDescriptor);

    Thread.sleep(2000);

    logger.info(">>> switch off");
    petFeederService.switchOff(feederId);
    feederDescriptor = petFeederService.getPetFeeder(feederId);
    logger.info("" + feederDescriptor);
  }
}