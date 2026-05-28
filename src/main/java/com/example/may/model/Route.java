package com.example.may.model;

import java.util.Arrays;

public enum Route {

    CBD_RONGAI("CBD - Rongai", "cbd-rongai"),
    CBD_GITHURAI("CBD - Githurai", "cbd-githurai"),
    CBD_WESTLANDS("CBD - Westlands", "cbd-westlands"),
    CBD_KAWANGWARE("CBD - Kawangware", "cbd-kawangware");

    private final String label;
    private final String key;

    Route(String label, String key) {
        this.label = label;
        this.key = key;
    }

    public String getLabel() {
        return label;
    }

    public String getKey() {
        return key;
    }

    public static Route fromKey(String value) {
        if (value == null) {
            return CBD_RONGAI;
        }
        return Arrays.stream(values())
                .filter(route -> route.key.equalsIgnoreCase(value) || route.name().equalsIgnoreCase(value))
                .findFirst()
                .orElse(CBD_RONGAI);
    }
}