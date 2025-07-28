// Datei: src/main/java/de/hhn/it/devtools/components/plantcare/PlantWarningListener.java
package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.Plant;
import java.util.List;

/**
 * Listener‑Interface, das benachrichtigt wird, sobald eine Pflanze Warnungen erzeugt.
 */
public interface PlantWarningListener {
    /**
     * Wird aufgerufen, wenn für die angegebene Pflanze mindestens eine Warnung vorliegt.
     *
     * @param plant    die Pflanze, die betroffen ist
     * @param warnings die Liste der generierten Warntextzeilen
     */
    void onWarning(Plant plant, List<String> warnings);
}
