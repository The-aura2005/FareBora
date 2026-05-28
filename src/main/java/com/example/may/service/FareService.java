package com.example.may.service;

import java.util.EnumMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.may.model.FareQuote;
import com.example.may.model.Route;
import com.example.may.model.TimeBand;
import com.example.may.model.VehicleMode;

@Service
public class FareService {

    private final Map<Route, Map<VehicleMode, Integer>> baseFares = new EnumMap<>(Route.class);

    public FareService() {
        register(Route.CBD_RONGAI, 120, 180, 80);
        register(Route.CBD_GITHURAI, 100, 150, 70);
        register(Route.CBD_WESTLANDS, 80, 120, 60);
        register(Route.CBD_KAWANGWARE, 90, 140, 65);
    }

    private void register(Route route, int matatuFare, int busFare, int bodaFare) {
        Map<VehicleMode, Integer> fares = new EnumMap<>(VehicleMode.class);
        fares.put(VehicleMode.MATATU, matatuFare);
        fares.put(VehicleMode.BUS, busFare);
        fares.put(VehicleMode.BODA, bodaFare);
        baseFares.put(route, fares);
    }

    public FareQuote quote(String routeValue, String modeValue, String timeValue, Integer amountPaid) {
        Route route = Route.fromKey(routeValue);
        VehicleMode mode = VehicleMode.fromValue(modeValue);
        TimeBand timeBand = TimeBand.fromValue(timeValue);

        int baseFare = baseFares.getOrDefault(route, baseFares.get(Route.CBD_RONGAI)).get(mode);
        int estimatedFare = roundToNearestFive(baseFare * timeBand.getMultiplier());
        int minFare = roundToNearestFive(estimatedFare * 0.9);
        int maxFare = roundToNearestFive(estimatedFare * 1.1);

        FareQuote quote = new FareQuote();
        quote.setRoute(route.getLabel());
        quote.setMode(mode.getLabel());
        quote.setTime(timeBand.getLabel());
        quote.setEstimatedFare(estimatedFare);
        quote.setMinFare(minFare);
        quote.setMaxFare(maxFare);

        if (amountPaid != null) {
            quote.setAmountPaid(amountPaid);
            quote.setDifference(amountPaid - estimatedFare);
            if (amountPaid > maxFare) {
                quote.setVerdict("Likely overcharged by KES " + (amountPaid - maxFare));
            } else if (amountPaid < minFare) {
                quote.setVerdict("Below expected fare by KES " + (minFare - amountPaid));
            } else {
                quote.setVerdict("Within fair fare range");
            }
        }

        return quote;
    }

    private int roundToNearestFive(double value) {
        return (int) (Math.round(value / 5.0) * 5);
    }
}