# HeatSafe

HeatSafe is a hackathon prototype that uses local weather forecasts to flag
potential medication storage risks.

**3rd Place · 2026 Health in Climate AI NYC Hackathon**

[Frontend demo](https://heatsafe-demo.netlify.app/)

## My contribution

I built the Java backend and integrated the National Weather Service API.
Given a latitude and longitude, `GET /api/risk` returns the forecast high,
when it occurs, and a risk classification for a demo medication. I also
prototyped CSV ingestion and openFDA drug-label lookup.

## Run locally

Requires JDK 25, Maven, and internet access for live forecasts.

```bash
mvn compile exec:java -Dexec.mainClass=org.example.ApiServer
```

With the server running, send a request from a second terminal:

```bash
curl 'http://localhost:8080/api/risk?lat=40.7558&lon=-73.9505'
```

## Prototype scope

The API uses a fixed medication and storage threshold. The CSV and openFDA
prototype runs separately through `Main.java` and requires a local input file.
