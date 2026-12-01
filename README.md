# HeatSafe

HeatSafe is a Java backend prototype that uses local weather forecasts to flag potential heat risks for medication storage.

**3rd Place · 2026 Health in Climate AI NYC Hackathon**

[Frontend demo](https://heatsafe-demo.netlify.app/)

## What I built

- **Weather integration.** I built a two-step National Weather Service integration. The backend uses latitude and longitude to find the hourly forecast URL, then parses the forecast with Jackson to identify the highest temperature and when it occurs.
- **Risk API.** I implemented `GET /api/risk` and put the threshold rules in a dedicated `RiskEngine`. The endpoint returns the forecast high, its timestamp, the demo medication’s storage threshold, a risk level, and an explanation as JSON. It returns HTTP 400 for missing or nonnumeric coordinates.
- **Medication data processing.** I prototyped a separate workflow using Apache Commons CSV and openFDA to read medication records and look up storage instructions in drug labels.

## Run locally

Requires JDK 25, Maven, and internet access for live forecasts. Start the API server from the repository root:

```bash
mvn compile exec:java -Dexec.mainClass=org.example.ApiServer
```

With the server running, send a request from a second terminal:

```bash
curl -i 'http://localhost:8080/api/risk?lat=40.7558&lon=-73.9505'
```

## Prototype scope

The HTTP endpoint uses a fixed demo medication and storage threshold. The CSV and openFDA workflow runs separately through `Main.java` and currently expects a local CSV path.
