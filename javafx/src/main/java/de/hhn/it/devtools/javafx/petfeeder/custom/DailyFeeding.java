package de.hhn.it.devtools.javafx.petfeeder.custom;

import javafx.beans.property.SimpleStringProperty;

public class DailyFeeding {
    private final SimpleStringProperty time;
    private final SimpleStringProperty foodDispensed;

    public DailyFeeding(String time, String foodDispensed) {
        this.time = new SimpleStringProperty(time);
        this.foodDispensed = new SimpleStringProperty(foodDispensed);
    }

    public String getTime() { return time.get(); }
    public String getFoodDispensed() { return foodDispensed.get(); }
}