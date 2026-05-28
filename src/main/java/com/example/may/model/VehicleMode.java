package com.example.may.model;

import java.util.Arrays;

public enum VehicleMode {

    MATATU("Matatu"),
    BODA("Boda"),
    BUS("Bus");

    private final String label;

    VehicleMode(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static VehicleMode fromValue(String value) {
        if (value == null) {
            return MATATU;
        }
        return Arrays.stream(values())
                .filter(mode -> mode.name().equalsIgnoreCase(value) || mode.label.equalsIgnoreCase(value))
                .findFirst()
                .orElse(MATATU);
    }
}