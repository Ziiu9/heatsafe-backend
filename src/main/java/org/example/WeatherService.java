package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class WeatherService {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public WeatherResult getWeather(
            double latitude,
            double longitude
    ) {

        try {

            String pointUrl =
                    "https://api.weather.gov/points/"
                            + latitude + "," + longitude;

            HttpRequest pointRequest = HttpRequest.newBuilder()
                    .uri(URI.create(pointUrl))
                    .header("User-Agent", "HeatSafe Hackathon")
                    .GET()
                    .build();

            HttpResponse<String> pointResponse =
                    client.send(
                            pointRequest,
                            HttpResponse.BodyHandlers.ofString()
                    );

            if (pointResponse.statusCode() != 200) {
                return null;
            }

            JsonNode pointJson =
                    mapper.readTree(pointResponse.body());

            String hourlyUrl =
                    pointJson
                            .get("properties")
                            .get("forecastHourly")
                            .asText();


            HttpRequest weatherRequest = HttpRequest.newBuilder()
                    .uri(URI.create(hourlyUrl))
                    .header("User-Agent", "HeatSafe Hackathon")
                    .GET()
                    .build();

            HttpResponse<String> weatherResponse =
                    client.send(
                            weatherRequest,
                            HttpResponse.BodyHandlers.ofString()
                    );

            if (weatherResponse.statusCode() != 200) {
                return null;
            }

            JsonNode weatherJson =
                    mapper.readTree(weatherResponse.body());

            JsonNode periods =
                    weatherJson
                            .get("properties")
                            .get("periods");


            int maxTemperature =
                    Integer.MIN_VALUE;

            String hottestTime = "";


            for (JsonNode period : periods) {

                int temperature =
                        period.get("temperature").asInt();

                String unit =
                        period.get("temperatureUnit").asText();

                if (!unit.equals("F")) {
                    continue;
                }

                if (temperature > maxTemperature) {

                    maxTemperature = temperature;

                    hottestTime =
                            period.get("startTime").asText();
                }
            }


            RiskEngine riskEngine =
                    new RiskEngine();

            String riskLevel =
                    riskEngine.calculateRisk(maxTemperature);


            return new WeatherResult(
                    maxTemperature,
                    hottestTime,
                    riskLevel
            );

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }
}