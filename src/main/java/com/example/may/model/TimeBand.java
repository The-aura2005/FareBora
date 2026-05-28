package com.example.may.model;

import java.util.Arrays;

public enum TimeBand {

    NORMAL("Normal", 1.0),
    PEAK("Peak", 1.3),
    RAIN("Rain", 1.25),
    NIGHT("Night", 1.5);

    private final String label;
    private final double multiplier;

    TimeBand(String label, double multiplier) {
        this.label = label;
        this.multiplier = multiplier;
    }

    public String getLabel() {
        return label;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public static TimeBand fromValue(String value) {
        if (value == null) {
            return NORMAL;
        }
        return Arrays.stream(values())
                .filter(timeBand -> timeBand.name().equalsIgnoreCase(value) || timeBand.label.equalsIgnoreCase(value))
                .findFirst()
                .orElse(NORMAL);
    }
}