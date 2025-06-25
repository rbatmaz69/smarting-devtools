package de.hhn.it.devtools.components.petfeederservice.junit;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.PetFeederConfiguration;
import de.hhn.it.devtools.components.petfeederservice.PetFeeder;
import de.hhn.it.devtools.components.petfeederservice.feederstates.ErrorState;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalTime;

public class TestPetFeederBadCases {

    @Test
    public void testFeedingTimeBadCase() throws IllegalParameterException {
      PetFeeder petFeeder = new PetFeeder(new PetFeederConfiguration("Loc", "Name"));

      // Test for adding a null feeding time
      Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.addFeedingTime(null));

      // Test for deleting a non-existing feeding time
      Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.deleteFeedingTime(LocalTime.now()));

      // Test for adding a duplicate feeding time
      petFeeder.addFeedingTime(LocalTime.of(10, 0));
      Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.addFeedingTime(LocalTime.of(10, 0)));
    }


    @Test
    public void testFeedingIntervalBadCase() {
        PetFeederConfiguration configuration = new PetFeederConfiguration("Test Location", "feederName");
        PetFeeder petFeeder = new PetFeeder(configuration);

        // Test for scheduling feeding interval with null parameters
        Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.scheduleFeedingInterval(null, LocalTime.of(10, 0), Duration.ofHours(1)));

        Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.scheduleFeedingInterval(LocalTime.of(10, 0), null, Duration.ofHours(1)));

        Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.scheduleFeedingInterval(LocalTime.of(10, 0), LocalTime.of(9, 0), null));

        LocalTime startTime = LocalTime.of(10, 0);
        LocalTime endTime = LocalTime.of(11, 0);
        Duration intervalDuration = Duration.ofHours(1);

        // Test for scheduling feeding interval with end time before start time
        Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.scheduleFeedingInterval(endTime, startTime, intervalDuration));

        // Test for scheduling feeding interval with negative or zero duration
        Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.scheduleFeedingInterval(startTime, endTime.plusHours(2), Duration.ofHours(-1)));
        Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.scheduleFeedingInterval(startTime, endTime.plusHours(2), Duration.ZERO));
    }

    @Test
    public void testFeedingAndRefillBadCase() throws IllegalParameterException {
        PetFeeder petFeeder = new PetFeeder(new PetFeederConfiguration("Loc", "Name"));

        petFeeder.switchOn();

        // Test for refilling food with invalid amounts
        Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.refillFood(-10));
        Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.refillFood(0));

        // Test for refilling food beyond capacity
        Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.refillFood(1200));

        int foodToRefill = 900;
        petFeeder.refillFood(foodToRefill);

        Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.refillFood(101));

        Assertions.assertEquals(foodToRefill, petFeeder.getFillLevel());

        // Test for dispensing food with amount greater than available food
        Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.dispenseFood(foodToRefill + 1));

        // Test for dispensing food with invalid amounts
        Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.dispenseFood(-10));
        Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.dispenseFood(0));

        // Test for dispensing food exceeding the maximum capacity
        Assertions.assertThrows(IllegalParameterException.class, () -> petFeeder.dispenseFood(1001));

        Assertions.assertEquals(foodToRefill, petFeeder.getFillLevel());

        // No food dispensed yet
        Assertions.assertEquals(0, petFeeder.getConfiguration().feedCount());
    }

    @Test
    public void testStatesBadCase() throws InterruptedException, IllegalParameterException {
        PetFeeder petFeeder = new PetFeeder(new PetFeederConfiguration("Loc", "Name"));

        Assertions.assertEquals("INACTIVE", petFeeder.getState().name());

        // Test for switching off the feeder when it is already off
        Assertions.assertThrows(IllegalStateException.class, petFeeder::switchOff);

        // Test feeding and refilling food when the feeder is inactive
        Assertions.assertThrows(IllegalStateException.class, petFeeder::clean);

        petFeeder.refillFood(10);
        Assertions.assertThrows(IllegalStateException.class, () -> petFeeder.dispenseFood(10));


        petFeeder.switchOn();

        // Test for switching on the feeder when it is already on
        Assertions.assertThrows(IllegalStateException.class, petFeeder::switchOn);

        petFeeder.clean();
        // Test for cleaning the feeder when it is in a cleaning state
        Assertions.assertThrows(IllegalStateException.class, petFeeder::clean);
        // Test for actions when the feeder is in a cleaning state
        Assertions.assertThrows(IllegalStateException.class, () -> petFeeder.dispenseFood(10));
        Assertions.assertThrows(IllegalStateException.class, petFeeder::switchOff);
        Assertions.assertThrows(IllegalStateException.class, petFeeder::switchOn);
        Thread.sleep(2000); // Wait for the cleaning state to finish

        // refill to avoid IllegalParameterException in dispenseFood
        petFeeder.refillFood(10);
        // Test for dispensing food when the feeder is already dispensing food
        Assertions.assertThrows(IllegalStateException.class, () -> petFeeder.dispenseFood(10));
        // Test actions when the feeder is dispensing food
        Assertions.assertThrows(IllegalStateException.class, petFeeder::clean);
        Assertions.assertThrows(IllegalStateException.class, petFeeder::switchOn);
        Assertions.assertThrows(IllegalStateException.class, petFeeder::switchOff);

        // Test all actions when the feeder is in an error state
        petFeeder.setFeederState(new ErrorState(petFeeder));
        Assertions.assertThrows(IllegalStateException.class, () -> petFeeder.dispenseFood(10));
        Assertions.assertThrows(IllegalStateException.class, petFeeder::clean);
        Assertions.assertThrows(IllegalStateException.class, petFeeder::switchOn);

        // Test switching off the feeder when it is in an error state
        Assertions.assertDoesNotThrow(petFeeder::switchOff);
    }
}