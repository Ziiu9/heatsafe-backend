package org.example;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.FileReader;
import java.io.Reader;

public class Main {

    public static void main(String[] args) {

        String filePath =
                "/Users/zia/Desktop/CornellTech/hackathon/dataset/patient infor/medications.csv";

        // Demo patient
        String patientId =
                "2c71dd97-7085-416a-aa07-d675bbe3adf2";

        OpenFDAService openFDAService =
                new OpenFDAService();

        try (
                Reader reader = new FileReader(filePath);

                CSVParser parser = CSVFormat.DEFAULT
                        .builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .build()
                        .parse(reader)
        ) {

            for (CSVRecord record : parser) {

                // 1. Only look at our demo patient
                if (!record.get("PATIENT").equals(patientId)) {
                    continue;
                }

                String description =
                        record.get("DESCRIPTION");

                // 2. For now, only look for Insulin Lispro
                if (!description.toLowerCase().contains("insulin lispro")) {
                    continue;
                }

                System.out.println("===== DEMO PATIENT =====");
                System.out.println("Patient ID: " + patientId);
                System.out.println("Medication: " + description);

                // 3. Query openFDA
                String storageCondition =
                        openFDAService.getStorageCondition("Insulin Lispro");

                System.out.println();
                System.out.println("===== STORAGE CONDITION =====");
                System.out.println(storageCondition);

                System.out.println();
                System.out.println("===== WEATHER =====");

                WeatherService weatherService =
                        new WeatherService();

                weatherService.getWeather(
                        40.7558,
                        -73.9505
                );
                // We found what we need, so stop searching
                break;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}