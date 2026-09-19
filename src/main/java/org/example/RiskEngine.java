package org.example;

public class RiskEngine {

    private static final double MAX_TEMP_F = 86.0;

    public String calculateRisk(double temperatureF) {

        if (temperatureF > MAX_TEMP_F) {
            return "ALERT";
        }

        if (temperatureF >= 80) {
            return "WATCH";
        }

        return "OK";
    }
}