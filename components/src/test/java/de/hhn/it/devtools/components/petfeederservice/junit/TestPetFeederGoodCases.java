package de.hhn.it.devtools.components.petfeederservice.junit;
import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.PetFeederConfiguration;
import de.hhn.it.devtools.components.petfeederservice.PetFeeder;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;

public class TestPetFeederGoodCases {

  private static final Logger log = LoggerFactory.getLogger(TestPetFeederGoodCases.class);

  @Test
  public void testPetFeederConfiguration() {
    String name = "feederName";
    String location = "Test Location";
    PetFeederConfiguration petFeederConfiguration = new PetFeederConfiguration(location, name);
    log.info("PetFeederConfiguration created with location: {}, name: {}", location, name);
    PetFeeder petFeeder = new PetFeeder(petFeederConfiguration);
    Assertions.assertEquals(petFeeder.getConfiguration().location(), location);
    Assertions.assertEquals(petFeeder.getConfiguration().name(), name);
    Assertions.assertEquals(petFeeder.getConfiguration().feedCount(), 0);
    Assertions.assertEquals(petFeeder.getConfiguration().feedLevel(), 0);
    Assertions.assertTrue(petFeeder.getConfiguration().feedingTimes().isEmpty());
    Assertions.assertFalse(petFeeder.getConfiguration().interval().isDefined());
    Assertions.assertTrue(petFeeder.getConfiguration().interval().getFeedingTimesOfInterval().isEmpty());
  }

  @Test
  public void testFeedingTime() throws IllegalParameterException {
    PetFeederConfiguration configuration = new PetFeederConfiguration("Test Location", "feederName");
    PetFeeder petFeeder = new PetFeeder(configuration);
    LocalTime feedingTime = LocalTime.now().plusSeconds(2);
    petFeeder.addFeedingTime(feedingTime);
    petFeeder.startFeedingScheduler();
    Assertions.assertNotNull(petFeeder.getFeedingTimes());
    Assertions.assertEquals(1, petFeeder.getFeedingTimes().size());
    petFeeder.deleteFeedingTime(feedingTime);
    Assertions.assertTrue(petFeeder.getFeedingTimes().isEmpty());
    petFeeder.stopFeedingScheduler();
  }

  @Test
  public void testFeedingInterval() throws IllegalParameterException {
    PetFeederConfiguration configuration = new PetFeederConfiguration("Test Location", "feederName");
    PetFeeder petFeeder = new PetFeeder(configuration);
    LocalTime startTime = LocalTime.of(10, 0);
    LocalTime endTime = startTime.plusHours(2).plusMinutes(30);
    Duration intervalDuration = Duration.ofHours(1);
    petFeeder.scheduleFeedingInterval(startTime, endTime, intervalDuration);

    Assertions.assertTrue(petFeeder.getConfiguration().interval().isDefined());
    Assertions.assertEquals(3, petFeeder.getConfiguration().interval().getFeedingTimesOfInterval().size());

    List<LocalTime> feedingTimes = petFeeder.getConfiguration().interval().getFeedingTimesOfInterval();

    Assertions.assertEquals(startTime, feedingTimes.getFirst());
    Assertions.assertEquals(feedingTimes.get(1), startTime.plusHours(1));
    Assertions.assertEquals(feedingTimes.get(2), endTime.minusMinutes(30));

    petFeeder.deleteFeedingInterval();

    Assertions.assertFalse(petFeeder.getConfiguration().interval().isDefined());
    Assertions.assertTrue(petFeeder.getConfiguration().interval().getFeedingTimesOfInterval().isEmpty());
  }

  @Test
  public void testFeedingAndRefill() throws IllegalParameterException, InterruptedException {
    PetFeederConfiguration configuration = new PetFeederConfiguration(
        "Test Location", "feederName");
    PetFeeder petFeeder = new PetFeeder(configuration);
    petFeeder.switchOn();

    Assertions.assertEquals(0, petFeeder.getFillLevel());
    Assertions.assertEquals(0, petFeeder.getConfiguration().feedCount());

    petFeeder.refillFood(100);

    Assertions.assertEquals(100, petFeeder.getFillLevel());

    petFeeder.dispenseFood(50);

    Assertions.assertEquals(1, petFeeder.getConfiguration().feedCount());
    Assertions.assertEquals(50, petFeeder.getFillLevel());
  }

  @Test
  public void testStates() throws IllegalParameterException, InterruptedException {
    PetFeederConfiguration configuration = new PetFeederConfiguration("Test Location", "feederName");
    PetFeeder petFeeder = new PetFeeder(configuration);
    petFeeder.refillFood(50);

    Assertions.assertEquals("INACTIVE", petFeeder.getState().name());

    petFeeder.switchOn();
    Assertions.assertEquals("ACTIVE", petFeeder.getState().name());

    petFeeder.dispenseFood(50);
    Thread.sleep(500);
    Assertions.assertEquals("OPEN", petFeeder.getState().name());
    Thread.sleep(3000);
    Assertions.assertEquals("ACTIVE", petFeeder.getState().name());

    petFeeder.clean();
    Assertions.assertEquals("SCHEDULED", petFeeder.getState().name());
    Thread.sleep(5000);
    Assertions.assertEquals("ACTIVE", petFeeder.getState().name());

    petFeeder.switchOff();
    Assertions.assertEquals("INACTIVE", petFeeder.getState().name());
  }
}