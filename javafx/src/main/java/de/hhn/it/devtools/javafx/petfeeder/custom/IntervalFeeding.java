package de.hhn.it.devtools.javafx.petfeeder.custom;

import javafx.beans.property.SimpleStringProperty;

public class IntervalFeeding {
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

    public String getStart() {
        return start.get();
    }
    public String getEnd() {
        return end.get();
    }
    public String getInterval() {
        return interval.get();
    }
    public String getFoodDispensed() {
        return foodDispensed.get();
    }
}
