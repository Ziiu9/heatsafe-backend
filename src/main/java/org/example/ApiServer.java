package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class ApiServer {

    public static void main(String[] args) {

        try {
            HttpServer server =
                    HttpServer.create(
                            new InetSocketAddress(8080),
                            0
                    );

            server.createContext(
                    "/api/risk",
                    ApiServer::handleRiskRequest
            );

            server.setExecutor(null);
            server.start();

            System.out.println("HeatSafe backend is running!");
            System.out.println(
                    "Example: http://localhost:8080/api/risk?lat=40.7558&lon=-73.9505"
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private static void handleRiskRequest(
            HttpExchange exchange
    ) throws IOException {

        try {

            // -----------------------------------
            // 1. Handle CORS preflight
            // -----------------------------------

            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Origin",
                    "*"
            );

            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Methods",
                    "GET, OPTIONS"
            );

            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Headers",
                    "Content-Type"
            );

            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }


            // -----------------------------------
            // 2. Read lat and lon from frontend
            // -----------------------------------

            String query =
                    exchange.getRequestURI().getQuery();

            if (query == null) {

                sendJson(
                        exchange,
                        400,
                        """
                        {
                          "error": "Missing latitude and longitude"
                        }
                        """
                );

                return;
            }

            Double latitude = null;
            Double longitude = null;

            String[] parameters =
                    query.split("&");

            for (String parameter : parameters) {

                String[] pair =
                        parameter.split("=");

                if (pair.length != 2) {
                    continue;
                }

                if (pair[0].equals("lat")) {
                    latitude =
                            Double.parseDouble(pair[1]);
                }

                if (pair[0].equals("lon")) {
                    longitude =
                            Double.parseDouble(pair[1]);
                }
            }


            if (latitude == null || longitude == null) {

                sendJson(
                        exchange,
                        400,
                        """
                        {
                          "error": "lat and lon are required"
                        }
                        """
                );

                return;
            }


            // -----------------------------------
            // 3. Demo patient + medication
            // -----------------------------------

            String patientId =
                    "2c71dd97-7085-416a-aa07-d675bbe3adf2";

            String medication =
                    "Insulin Lispro";

            int storageLimitF = 86;


            // -----------------------------------
            // 4. Get real NWS weather
            // -----------------------------------

            WeatherService weatherService =
                    new WeatherService();

            WeatherResult result =
                    weatherService.getWeather(
                            latitude,
                            longitude
                    );


            if (result == null) {

                sendJson(
                        exchange,
                        500,
                        """
                        {
                          "error": "Unable to retrieve weather data"
                        }
                        """
                );

                return;
            }


            // -----------------------------------
            // 5. Get calculated risk
            // -----------------------------------

            int forecastMax =
                    result.getMaxTemperature();

            String hottestTime =
                    result.getHottestTime();

            String riskLevel =
                    result.getRiskLevel();


            // -----------------------------------
            // 6. Create alert message
            // -----------------------------------

            String message;

            if (riskLevel.equals("ALERT")) {

                message =
                        "Forecast temperature may exceed "
                                + "the medication storage limit.";

            } else if (riskLevel.equals("WATCH")) {

                message =
                        "Forecast temperature is approaching "
                                + "the medication storage limit.";

            } else {

                message =
                        "No medication storage temperature "
                                + "concern detected in the forecast.";
            }


            // -----------------------------------
            // 7. Build JSON response
            // -----------------------------------

            String json = """
                    {
                      "patient_id": "%s",
                      "medication": "%s",
                      "latitude": %.4f,
                      "longitude": %.4f,
                      "storage_limit_f": %d,
                      "forecast_max_f": %d,
                      "hottest_time": "%s",
                      "risk_level": "%s",
                      "message": "%s"
                    }
                    """.formatted(
                    patientId,
                    medication,
                    latitude,
                    longitude,
                    storageLimitF,
                    forecastMax,
                    hottestTime,
                    riskLevel,
                    message
            );


            // -----------------------------------
            // 8. Send result to frontend
            // -----------------------------------

            sendJson(
                    exchange,
                    200,
                    json
            );


        } catch (NumberFormatException e) {

            sendJson(
                    exchange,
                    400,
                    """
                    {
                      "error": "Invalid latitude or longitude"
                    }
                    """
            );

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(
                    exchange,
                    500,
                    """
                    {
                      "error": "Internal server error"
                    }
                    """
            );
        }
    }


    private static void sendJson(
            HttpExchange exchange,
            int statusCode,
            String json
    ) throws IOException {

        byte[] response =
                json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json"
        );

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin",
                "*"
        );

        exchange.sendResponseHeaders(
                statusCode,
                response.length
        );

        try (OutputStream output =
                     exchange.getResponseBody()) {

            output.write(response);
        }
    }
}