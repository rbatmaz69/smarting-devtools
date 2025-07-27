package de.hhn.it.devtools.javafx.petfeeder.custom;

import javafx.beans.property.SimpleStringProperty;
import java.io.Serializable;

public class DailyFeeding implements Serializable {
    private final SimpleStringProperty time;
    private final SimpleStringProperty foodDispensed;

    public DailyFeeding(String time, String foodDispensed) {
        this.time = new SimpleStringProperty(time);
        this.foodDispensed = new SimpleStringProperty(foodDispensed);
    }

    public SimpleStringProperty timeProperty() { return time; }
    public SimpleStringProperty foodDispensedProperty() { return foodDispensed; }
    public void setFoodDispensed(String value) { foodDispensed.set(value); }
}