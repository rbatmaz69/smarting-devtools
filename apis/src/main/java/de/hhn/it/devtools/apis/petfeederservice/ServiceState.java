package de.hhn.it.devtools.apis.petfeederservice;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * The ServiceState object contains all data of the PetFeederService which need to be persisted
 * between different instantiations of the program.
 */
public class ServiceState implements Serializable {
  private static final org.slf4j.Logger logger =
          org.slf4j.LoggerFactory.getLogger(ServiceState.class);

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * List of all pet feeder configurations to be persisted and restored.
   */
  private final List<PetFeederConfiguration> petFeederConfigurationList;

  /**
   * Timestamp of creation of the object.
   */
  private final LocalDateTime created;

  /**
   * Constructs a ServiceState object and stores the timestamp information of the creation.
   */
  public ServiceState() {
    petFeederConfigurationList = new ArrayList<>();
    created = LocalDateTime.now();
    logger.info("ServiceState created at {}", created);
  }

  /**
   * Adds a pet feeder configuration to the ServiceState object.
   *
   * @param configuration configuration of a pet feeder
   */
  public void addConfiguration(final PetFeederConfiguration configuration) {
    petFeederConfigurationList.add(configuration);
  }

  /**
   * Returns the list of pet feeder configurations. This list may be empty.
   *
   * @return List of PetFeederConfiguration objects.
   */
  public List<PetFeederConfiguration> getPetFeederConfigurationList() {
    return petFeederConfigurationList;
  }

  /**
   * Returns the timestamp of the creation of the ServiceState object.
   *
   * @return LocalDateTime object marking the timestamp of creation of the ServiceState object
   */
  public LocalDateTime getCreated() {
    return created;
  }
}