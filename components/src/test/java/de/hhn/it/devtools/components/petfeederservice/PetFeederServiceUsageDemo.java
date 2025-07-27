package de.hhn.it.devtools.components.petfeederservice;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.FoodType;
import de.hhn.it.devtools.apis.petfeederservice.PetFeederConfiguration;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class PetFeederServiceUsageDemo {


  private static final org.slf4j.Logger logger =
          org.slf4j.LoggerFactory.getLogger(PetFeederServiceUsageDemo.class);

  public static void main(String[] args) throws IllegalParameterException, InterruptedException {

    PetFeederControllerService petFeederControllerService = new PetFeederControllerService();

    PetFeederConfiguration configuration1 = new PetFeederConfiguration("living room", "marsik");
    PetFeederConfiguration configuration2 = new PetFeederConfiguration("kitchen", "luna");
    PetFeederConfiguration configuration3 = new PetFeederConfiguration("balcony", "tiger");


    petFeederControllerService.addPetFeeder(configuration1);
    petFeederControllerService.addPetFeeder(configuration2);
    petFeederControllerService.addPetFeeder(configuration3);

    List<PetFeederConfiguration> petFeederConfigurations =
            petFeederControllerService.getPetFeeders();

    UUID petFeederId1 = petFeederConfigurations.getFirst().id();


    logger.debug(">>> switch on pet feeder");
    petFeederControllerService.switchOn(petFeederId1);
    configuration1 = petFeederControllerService.getPetFeeder(petFeederId1);
    logger.debug("" + configuration1);

    Thread.sleep(3000);

    configuration1 = petFeederControllerService.getPetFeeder(petFeederId1);
    logger.debug("" + configuration1);

    // schedule feeding and start scheduler
    logger.debug(">>> schedule feeding");
    petFeederControllerService.scheduleFeeding(
        petFeederId1, LocalTime.now().plusSeconds(3),  100, FoodType.DRY);
    configuration1 = petFeederControllerService.getPetFeeder(petFeederId1);
    logger.debug("" + configuration1);

    Thread.sleep(3000);

    configuration1 = petFeederControllerService.getPetFeeder(petFeederId1);
    logger.debug("" + configuration1);

    PetFeeder petFeeder1 = new PetFeeder(configuration1);
    petFeeder1.startFeedingScheduler();


    logger.debug(">>> clean pet feeder");
    petFeederControllerService.clean(petFeederId1);
    configuration1 = petFeederControllerService.getPetFeeder(petFeederId1);
    logger.debug("" + configuration1);

    Thread.sleep(3000);

    configuration1 = petFeederControllerService.getPetFeeder(petFeederId1);
    logger.debug("" + configuration1);

    // trigger immediate feeding
    logger.debug(">>> dispense food");
    petFeederControllerService.dispenseFood(
        petFeederId1, 10, FoodType.DRY);

    configuration1 = petFeederControllerService.getPetFeeder(petFeederId1);
    logger.debug("" + configuration1);

    Thread.sleep(3000);

    configuration1 = petFeederControllerService.getPetFeeder(petFeederId1);
    logger.debug("" + configuration1);


    // switch off the pet feeder
    logger.debug(">>> switch off pet feeder");
    petFeeder1.stopFeedingScheduler();
    petFeederControllerService.switchOff(petFeederId1);
    logger.debug("" + configuration1);

    Thread.sleep(1000);

    configuration1 = petFeederControllerService.getPetFeeder(petFeederId1);
    logger.debug("" + configuration1);

    Thread.sleep(5000);

    System.exit(0);
  }
}
