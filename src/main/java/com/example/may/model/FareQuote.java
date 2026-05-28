package com.example.may.model;

public class FareQuote {

    private String route;
    private String mode;
    private String time;
    private int estimatedFare;
    private int minFare;
    private int maxFare;
    private String verdict;
    private Integer amountPaid;
    private Integer difference;

    public String getRoute() {
        return route;
    }

    public void setRoute(String route) {
        this.route = route;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public int getEstimatedFare() {
        return estimatedFare;
    }

    public void setEstimatedFare(int estimatedFare) {
        this.estimatedFare = estimatedFare;
    }

    public int getMinFare() {
        return minFare;
    }

    public void setMinFare(int minFare) {
        this.minFare = minFare;
    }

    public int getMaxFare() {
        return maxFare;
    }

    public void setMaxFare(int maxFare) {
        this.maxFare = maxFare;
    }

    public String getVerdict() {
        return verdict;
    }

    public void setVerdict(String verdict) {
        this.verdict = verdict;
    }

    public Integer getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(Integer amountPaid) {
        this.amountPaid = amountPaid;
    }

    public Integer getDifference() {
        return difference;
    }

    public void setDifference(Integer difference) {
        this.difference = difference;
    }
}