package de.hhn.it.devtools.components.petfeederservice;

import de.hhn.it.devtools.apis.exceptions.IllegalParameterException;
import de.hhn.it.devtools.apis.petfeederservice.FoodType;
import de.hhn.it.devtools.apis.petfeederservice.PetFeederConfiguration;
import de.hhn.it.devtools.apis.petfeederservice.PetFeederListener;
import de.hhn.it.devtools.apis.petfeederservice.State;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Map;
import java.util.UUID;

/**
 * Interface to a pet feeder device to allow remote control of it.
 */
public interface PetFeederInterface {

  int CAPACITY = 1000;

  void switchOn() throws IllegalStateException;

  void switchOff() throws IllegalStateException;

  void addCallback(PetFeederListener listener) throws IllegalParameterException;

  void removeCallback(PetFeederListener listener) throws IllegalParameterException;

  void dispenseFood(int amount, FoodType foodtype) throws IllegalParameterException, IllegalStateException;

  void refillFood(int amount) throws IllegalParameterException;

  void clean() throws IllegalParameterException;

  void scheduleFeeding(LocalTime localtime, int amount, FoodType foodtype)
          throws IllegalParameterException, IllegalStateException;

  void deleteFeeding(LocalTime localtime) throws IllegalParameterException;

  void scheduleFeedingInterval(LocalTime intervalStart, LocalTime intervalEnd, Duration duration, int amount, FoodType foodtype)
          throws IllegalParameterException, IllegalStateException;

  void deleteFeedingInterval() throws IllegalParameterException;

  PetFeederConfiguration getConfiguration();

  UUID getId();

  FoodType getFoodType();

  int getFeedCount();

  Map<LocalTime, Integer> getFeedingTimes();

  Object[] getFeedingSchedule();

  State getState();
}