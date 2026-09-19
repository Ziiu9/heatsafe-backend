package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class OpenFDAService {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public String getStorageCondition(String medicationName) {

        try {
            String encodedName =
                    URLEncoder.encode(medicationName, StandardCharsets.UTF_8);

            String url =
                    "https://api.fda.gov/drug/label.json"
                            + "?search=openfda.generic_name:%22"
                            + encodedName
                            + "%22&limit=1";

            System.out.println("Searching openFDA for: " + medicationName);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response =
                    client.send(
                            request,
                            HttpResponse.BodyHandlers.ofString()
                    );

            System.out.println("HTTP status: " + response.statusCode());

            if (response.statusCode() != 200) {
                return "";
            }

            JsonNode root = mapper.readTree(response.body());

            JsonNode results = root.get("results");

            if (results == null || results.isEmpty()) {
                return "";
            }

            JsonNode drug = results.get(0);

            // First choice: storage_and_handling
            JsonNode storage = drug.get("storage_and_handling");

            if (storage != null &&
                    storage.isArray() &&
                    !storage.isEmpty()) {

                return storage.get(0).asText();
            }

            // Second choice: how_supplied
            JsonNode howSupplied = drug.get("how_supplied");

            if (howSupplied != null &&
                    howSupplied.isArray() &&
                    !howSupplied.isEmpty()) {

                return howSupplied.get(0).asText();
            }

            return "";

        } catch (Exception e) {
            System.out.println(
                    "Error looking up medication: " + medicationName
            );

            e.printStackTrace();

            return "";
        }
    }
}