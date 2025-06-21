package de.hhn.it.devtools.components.petfeederservice;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.*;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Consumer;

public class PetFeederControllerService implements PetFeederService, AdminPetFeederService {
    private final Map<UUID, PetFeeder> feeders;
    private final List<PetFeederUserListener> petFeederUserListener;

    public PetFeederControllerService() {
      feeders = new HashMap<>();
      petFeederUserListener = new ArrayList<>();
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
      notifyUserListeners((l) -> l.onPetFeederListChanged(getPetFeeders()));
    }

    @Override
    public void removePetFeeder(UUID feederId) throws IllegalParameterException {
      PetFeeder feeder = getFeederById(feederId);
      feeder.stopFeedingScheduler();
      feeders.remove(feederId);
      notifyUserListeners((l) -> l.onPetFeederListChanged(getPetFeeders()));
    }

    @Override
    public void loadState(ServiceState state) throws NullPointerException {
      if (state == null) {
        throw new NullPointerException("State cannot be null.");
      }
      feeders.clear();
      state.getPetFeederConfigurationList().forEach(feederConfig -> {
        PetFeeder petFeeder = new PetFeeder(feederConfig);
        petFeeder.startFeedingScheduler();
        feeders.put(feederConfig.id(), petFeeder);
      });
      notifyUserListeners((l) -> l.onPetFeederListChanged(getPetFeeders()));
    }
    @Override
    public ServiceState getStateForSave() {
        ServiceState state = new ServiceState();
        feeders.values().forEach(feeder -> state.addConfiguration(feeder.getConfiguration()));
        return state;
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
    public void refill(UUID id, int amount) throws IllegalParameterException, IllegalStateException {
      if (amount <= 0) {
        throw new IllegalParameterException("Amount must be greater than zero.");
      }
      if (!feeders.containsKey(id)) {
        throw new IllegalParameterException("PetFeeder with id " + id + " does not exist.");
      }
      getFeederById(id).refillFood(amount);
    }

    @Override
    public void clean(UUID id) throws IllegalParameterException, IllegalStateException {
      if (!feeders.containsKey(id)) {
        throw new IllegalParameterException("PetFeeder with id " + id + " does not exist.");
      }
      getFeederById(id).clean();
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
      if (feedingTime == null) {
        throw new IllegalParameterException("Feeding time cannot be null.");
      }
      getFeederById(id).deleteFeedingTime(feedingTime);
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
      getFeederById(id).scheduleFeedingInterval(intervalStart, intervalStop, duration);
    }

    @Override
    public void deleteFeedingInterval(UUID id) throws IllegalParameterException {
      getFeederById(id).deleteFeedingInterval();
    }

    @Override
    public State getState(UUID id) throws IllegalParameterException {
      return getFeederById(id).getState();
    }

    public void addUserListener(PetFeederUserListener listener) {
      if (listener == null) {
         throw new IllegalArgumentException("UserListener cannot be null.");
      }
      if (petFeederUserListener.contains(listener)) {
          throw new IllegalArgumentException("UserListener already exists.");
      }
      petFeederUserListener.add(listener);
    }

    public void removeUserListener(PetFeederUserListener listener) {
      if (listener == null) {
         throw new IllegalArgumentException("UserListener cannot be null.");
      }
    if (!petFeederUserListener.contains(listener)) {
         throw new IllegalArgumentException("listener" + listener + " not found to remove");
      }
      petFeederUserListener.remove(listener);
    }

    public List<PetFeederUserListener> getUserListeners() {
      return Collections.unmodifiableList(petFeederUserListener);
    }

   private void notifyUserListeners(final Consumer<PetFeederUserListener> consumer) {
     petFeederUserListener.forEach(consumer);
   }
}
