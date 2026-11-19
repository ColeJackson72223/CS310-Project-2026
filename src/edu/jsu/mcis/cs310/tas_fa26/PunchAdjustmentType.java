package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonKey;

public enum PunchAdjustmentType implements JsonKey {

    NONE("None"),
    SHIFT_START("Shift Start"),
    SHIFT_STOP("Shift Stop"),
    SHIFT_DOCK("Shift Dock"),
    LUNCH_START("Lunch Start"),
    LUNCH_STOP("Lunch Stop"),
    INTERVAL_ROUND("Interval Round");

    private final String description;

    private PunchAdjustmentType(String d) {
        description = d;
    }

    @Override
    public String toString() {
        return description;
    }
    @Override
    public String getKey() {
        return this.name().toLowerCase();
    }

    @Override
    public Object getValue() {
        return this.description;
    }
    // Object Serialization completed- Author: Braden Pierce

}
