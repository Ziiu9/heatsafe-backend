package org.example;

public class WeatherResult {

    private final int maxTemperature;
    private final String hottestTime;
    private final String riskLevel;

    public WeatherResult(
            int maxTemperature,
            String hottestTime,
            String riskLevel
    ) {
        this.maxTemperature = maxTemperature;
        this.hottestTime = hottestTime;
        this.riskLevel = riskLevel;
    }

    public int getMaxTemperature() {
        return maxTemperature;
    }

    public String getHottestTime() {
        return hottestTime;
    }

    public String getRiskLevel() {
        return riskLevel;
    }
}