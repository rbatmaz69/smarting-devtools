package de.hhn.it.devtools.javafx.petfeeder.custom;

import javafx.beans.property.SimpleStringProperty;
import java.io.Serializable;

public class IntervalFeeding implements Serializable {
    private final SimpleStringProperty start;
    private final SimpleStringProperty end;
    private final SimpleStringProperty interval;
    private final SimpleStringProperty foodDispensed;

    public IntervalFeeding(String start, String end, String interval, String foodDispensed) {
        this.start = new SimpleStringProperty(start);
        this.end = new SimpleStringProperty(end);
        this.interval = new SimpleStringProperty(interval);
        this.foodDispensed = new SimpleStringProperty(foodDispensed);
    }

    public SimpleStringProperty startProperty() {
        return start;
    }
    public SimpleStringProperty endProperty() {
        return end;
    }
    public SimpleStringProperty intervalProperty() {
        return interval;
    }
    public SimpleStringProperty foodDispensedProperty() {
        return foodDispensed;
    }
    public void setFoodDispensed(String value) { foodDispensed.set(value); }
    public SimpleStringProperty getFoodDispensedProperty() {
        return foodDispensed;
    }
}
