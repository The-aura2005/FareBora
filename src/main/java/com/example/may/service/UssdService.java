package com.example.may.service;

import java.util.Locale;

import org.springframework.stereotype.Service;

import com.example.may.model.FareQuote;

@Service
public class UssdService {

    private static final String[] ROUTES = {
            "CBD - Rongai",
            "CBD - Githurai",
            "CBD - Westlands",
            "CBD - Kawangware"
    };

    private static final String[] TIMES = {
            "Normal",
            "Peak hour",
            "Raining",
            "Night"
    };

    private final FareService fareService;

    public UssdService(FareService fareService) {
        this.fareService = fareService;
    }

    public String handle(String text) {
        String normalized = text == null ? "" : text.trim();
        if (normalized.isEmpty()) {
            return "CON Welcome to FareCheck\n1. Check fare\n2. Report overcharge";
        }

        String[] parts = normalized.split("\\*");
        if (parts.length == 1) {
            return handleRoot(parts[0]);
        }
        if (parts.length == 2) {
            return handleRouteSelection(parts[0], parts[1]);
        }
        if (parts.length == 3) {
            return handleFareSelection(parts[0], parts[1], parts[2]);
        }
        return "CON Welcome to FareCheck\n1. Check fare\n2. Report overcharge";
    }

    private String handleRoot(String selection) {
        switch (selection) {
            case "1":
                return "CON Select route:\n1. CBD - Rongai\n2. CBD - Githurai\n3. CBD - Westlands\n4. CBD - Kawangware";
            case "2":
                return "CON To report overcharge, use the mobile app or send your details after checking fare.";
            default:
                return "CON Welcome to FareCheck\n1. Check fare\n2. Report overcharge";
        }
    }

    private String handleRouteSelection(String rootSelection, String routeSelection) {
        if (!"1".equals(rootSelection)) {
            return handleRoot(rootSelection);
        }
        if (!isValidIndex(routeSelection, ROUTES.length)) {
            return "CON Select route:\n1. CBD - Rongai\n2. CBD - Githurai\n3. CBD - Westlands\n4. CBD - Kawangware";
        }
        return "CON Select time:\n1. Normal\n2. Peak hour\n3. Raining\n4. Night";
    }

    private String handleFareSelection(String rootSelection, String routeSelection, String timeSelection) {
        if (!"1".equals(rootSelection) || !isValidIndex(routeSelection, ROUTES.length)) {
            return handleRoot(rootSelection);
        }
        if (!isValidIndex(timeSelection, TIMES.length)) {
            return "CON Select time:\n1. Normal\n2. Peak hour\n3. Raining\n4. Night";
        }
        String route = ROUTES[index(routeSelection)];
        String time = TIMES[index(timeSelection)];
        FareQuote quote = fareService.quote(route, "Matatu", time, null);
        return String.format(Locale.US,
                "CON Fair fare: KES %d\nReply 0 to report overcharge\nReply 00 to go back",
                quote.getEstimatedFare());
    }

    private boolean isValidIndex(String value, int length) {
        return value != null && value.matches("[1-" + length + "]");
    }

    private int index(String value) {
        return Integer.parseInt(value) - 1;
    }
}