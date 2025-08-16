package de.hhn.it.devtools.apis.plantcare;

import java.util.List;

/**
 * Listener interface that gets notified when a plant generates warnings.
 */
public interface PlantAlertListener {
    /**
     * Called when one or more warnings are triggered for the given plant.
     *
     * @param plant    the plant that generated the warnings
     * @param warnings the list of generated warning messages
     */
    void onAlert(Plant plant, List<String> warnings);
}
