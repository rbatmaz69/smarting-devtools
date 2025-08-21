package de.hhn.it.devtools.components.plantcare;

import de.hhn.it.devtools.apis.plantcare.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlantCareServiceImplTest {

    /* ------------  minimale Sensor-Stubs ------------------------------- */
    static final class StubMoistureSensor extends MoistureSensor {
        private double current = 40.0;
        private boolean watered = false;

        /** liefert den jeweils aktuellen Wert */
        @Override public double getCurrentMoisture() { return current; }

        /** Simulation: gibt aktuellen Wert zurück */
        @Override public double generateData() { return current; }

        /** wird im Test aufgerufen, setzt Wert auf 60 % */
        @Override public void water() {
            watered = true;
            current = 60.0;
        }

        /** Methode mit Parameter überschreiben */
        @Override
        public void water(double idealMoisture) {
            watered = true;
            current = idealMoisture;
        }

        @Override public void skipHours(int h) { /* für diese Tests egal */ }

        /* Prüfhilfe */
        boolean wasWaterCalled() { return watered; }
    }

    static final class StubTemperatureSensor extends TemperatureSensor {
        private double current = 22.0;

        @Override public double getCurrentTemperature() { return current; }

        @Override public double generateData() { return current; }

        @Override public void skipHours(int h) { /* ignorieren */ }
    }

    /* ------------  minimaler Plant-Stub -------------------------------- */
    static final class StubPlant extends Plant {
        StubPlant(String name) {
            super(name,
                new PlantSpecies("StubSpecies",
                    new PlantCareInstruction(0.5, 3),
                    15.0,
                    25.0,
                    60.0),
                "");
        }
    }


    /* ------------  Test-Fixtures -------------------------------------- */
    private StubMoistureSensor moistureSensor;
    private StubTemperatureSensor temperatureSensor;
    private ScenarioController scenarioController;
    private PlantCareServiceImpl service;
    private StubPlant plant;
    private DemoControlFacadeImpl facade;

    @BeforeEach
    void setUp() {
        moistureSensor = new StubMoistureSensor();
        temperatureSensor = new StubTemperatureSensor();
        scenarioController = new ScenarioController();
        service = new PlantCareServiceImpl();
        facade = new DemoControlFacadeImpl(service);

        plant = new StubPlant("Basil");
        facade.registerPlant(plant, moistureSensor, temperatureSensor);
    }

    /* ---------------------  Tests  ------------------------------------ */

    @Test
    void getCurrentCondition_returnsLiveValues() {
        PlantCondition cond = service.getCurrentCondition(plant);

        assertEquals(22.0, cond.temperature(), 0.0001);
        assertEquals(40.0, cond.moisture(), 0.0001);
    }

    @Test
    void waterPlant_updatesSensor_andPlantState() {
        service.waterPlant(plant);

        // Sensor wurde wirklich bewässert
        assertTrue(moistureSensor.wasWaterCalled());

        // Plant-Objekt hat den neuen Wert bekommen
        assertEquals(moistureSensor.getCurrentMoisture(), plant.getMoistureLevel(), 0.0001);
    }

    @Test
    void simulate_updatesPlantWithGeneratedData() {
        moistureSensor.current = 35.0;   // neuer Messwert

        facade.simulate();

        assertEquals(35.0, plant.getMoistureLevel(), 0.0001);
    }

    @Test
    @DisplayName("getWarnings should return TEMP_TOO_LOW when temperature is below minimum")
    void getWarnings_returnsTempTooLow() {
        temperatureSensor.current = 10.0;
        moistureSensor.current = 60.0;

        PlantCondition current = service.getCurrentCondition(plant);
        IdealCondition ideal = new IdealCondition(25.0, 15.0, 60.0);

        List<CareWarningType> warnings = service.getWarnings(current, ideal);

        assertEquals(1, warnings.size());
        assertEquals(CareWarningType.TEMP_TOO_LOW, warnings.get(0));
    }

    @Test
    @DisplayName("getWarnings should return MOISTURE_TOO_HIGH when moisture is too high")
    void getWarnings_returnsMoistureTooHigh() {
        PlantSpecies species = plant.getSpecies();
        IdealCondition ideal = new IdealCondition(
            species.getMaxIdealTemperature(),
            species.getMinIdealTemperature(),
            species.getIdealMoisture()
        );

        temperatureSensor.current = species.getMinIdealTemperature() + 1;

        moistureSensor.current = species.getIdealMoisture() + 11;

        PlantCondition current = service.getCurrentCondition(plant);

        List<CareWarningType> warnings = service.getWarnings(current, ideal);

        assertEquals(1, warnings.size(), "Expected exactly one warning for high moisture.");
        assertEquals(CareWarningType.MOISTURE_TOO_HIGH, warnings.get(0));
    }

    @Test
    @DisplayName("simulate should notify listener on new alert state")
    void simulate_notifiesListenerOnNewAlertState() {
        AtomicReference<List<String>> receivedWarningsRef = new AtomicReference<>();
        PlantAlertListener testListener = (p, warnings) -> {
            if (p.getName().equals("Basil")) {
                receivedWarningsRef.set(warnings);
            }
        };
        service.registerPlantAlertListener(testListener);

        temperatureSensor.current = 30.0;
        moistureSensor.current = 40.0;

        facade.simulate();

        assertNotNull(receivedWarningsRef.get(), "Listener wurde nicht aufgerufen!");
        assertEquals(1, receivedWarningsRef.get().size());
        assertEquals(PlantAlertType.CACTUS_MODE.getMessage(), receivedWarningsRef.get().get(0));
    }

    @Test
    @DisplayName("simulate should NOT notify listener if alert state is unchanged")
    void simulate_doesNotNotifyListenerOnUnchangedState() {
        AtomicReference<List<String>> receivedWarningsRef = new AtomicReference<>();
        PlantAlertListener testListener = (p, warnings) -> receivedWarningsRef.set(warnings);
        service.registerPlantAlertListener(testListener);

        temperatureSensor.current = 30.0;
        moistureSensor.current = 40.0;
        facade.simulate();
        assertNotNull(receivedWarningsRef.get(), "Listener sollte beim ersten Mal aufgerufen werden.");

        receivedWarningsRef.set(null);

        facade.simulate();

        assertNull(receivedWarningsRef.get(), "Listener sollte bei unverändertem Zustand nicht erneut aufgerufen werden.");
    }
}
