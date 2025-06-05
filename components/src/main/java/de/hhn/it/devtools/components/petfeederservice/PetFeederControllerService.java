package de.hhn.it.devtools.components.petfeederservice;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.*;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;

public class PetFeederControllerService implements PetFeederService, AdminPetFeederService {
    private final Map<UUID, PetFeeder> feeders;

    public PetFeederControllerService() {
        feeders = new HashMap<>();
    }

    private PetFeeder getFeederById(UUID id) throws IllegalParameterException {
        if (!feeders.containsKey(id)) {
            throw new IllegalParameterException("PetFeeder with id " + id + " does not exist.");
        }
        return feeders.get(id);
    }

    @Override
    public synchronized void addPetFeeder(PetFeederConfiguration configuration) throws IllegalParameterException {
        if (configuration == null || feeders.containsKey(configuration.id())) {
            throw new IllegalParameterException("Invalid or duplicate PetFeeder configuration.");
        }
        PetFeeder petFeeder = new PetFeeder(configuration);
        petFeeder.startFeedingScheduler(); // start the feeding loop
        feeders.put(configuration.id(), petFeeder);
    }

    @Override
    public void removePetFeeder(UUID feederId) throws IllegalParameterException {
        PetFeeder feeder = getFeederById(feederId);
        feeder.stopFeedingScheduler();
        feeders.remove(feederId);
    }

    @Override
    public void loadState(ServiceState state) throws IllegalStateException, NullPointerException {

    }

    @Override
    public List<PetFeederConfiguration> getPetFeeders() {
        List<PetFeederConfiguration> petFeeders = new ArrayList<>();
        feeders.values().forEach(p -> petFeeders.add(p.getConfiguration()));
        return petFeeders;
    }

    @Override
    public PetFeederConfiguration getPetFeeder(UUID id) throws IllegalParameterException {
        return getFeederById(id).getConfiguration();
    }

    @Override
    public void addCallback(UUID id, PetFeederListener listener) throws IllegalParameterException {
        getFeederById(id).addListener(listener);
    }

    @Override
    public void removeCallback(UUID id, PetFeederListener listener) throws IllegalParameterException {
        getFeederById(id).removeListener(listener);
    }

    @Override
    public void switchOn(UUID id) throws IllegalParameterException {
        getFeederById(id).switchOn();
    }

    @Override
    public void switchOff(UUID id) throws IllegalParameterException {
        getFeederById(id).switchOff();
    }

    @Override
    public void dispenseFood(UUID id, int amount, FoodType foodType) throws IllegalParameterException {
        if (amount <= 0) {
            throw new IllegalParameterException("Amount must be greater than zero.");
        }
        getFeederById(id).dispenseFood(amount);
    }

    @Override
    public void scheduleFeeding(UUID id, LocalTime feedingTime, int amount, FoodType foodType)
            throws IllegalParameterException {
        if (feedingTime == null) {
            throw new IllegalParameterException("Feeding time cannot be null.");
        }
        getFeederById(id).addFeedingTime(feedingTime);
    }

    @Override
    public void deleteFeeding(UUID id, LocalTime feedingTime) throws IllegalParameterException {
        getFeederById(id).removeFeedingTime(feedingTime);
    }

    @Override
    public void scheduleFeedingInterval(UUID id, LocalTime intervalStart, LocalTime intervalStop,
                                        Duration duration, int amount, FoodType foodType)
            throws IllegalParameterException {
        if (intervalStart == null || intervalStop == null || duration == null) {
            throw new IllegalParameterException("Start, stop, or duration cannot be null.");
        }

        if (duration.isNegative() || duration.isZero()) {
            throw new IllegalParameterException("Duration must be positive.");
        }

        if (intervalStop.isBefore(intervalStart)) {
            throw new IllegalParameterException("Stop time must be after start time.");
        }

        PetFeeder feeder = getFeederById(id);

        // Generate and add feeding times
        LocalTime time = intervalStart;
        while (!time.isAfter(intervalStop)) {
            feeder.addFeedingTime(time);
            time = time.plus(duration);
        }
    }

    @Override
    public void deleteFeedingInterval(UUID id) throws IllegalParameterException {
        getFeederById(id).clearFeedingTimes();
    }

    @Override
    public State getState(UUID id) throws IllegalParameterException {
        return getFeederById(id).getState();
    }
}
