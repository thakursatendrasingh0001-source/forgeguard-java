# ForgeGuard — Industrial Power Quality Incident Intelligence

ForgeGuard is a Java 21 + Spring Boot portfolio project that ingests electrical power-quality measurements and produces transparent, explainable incident classifications. It is designed as a practical engineering software demo: the initial release uses configurable demonstration thresholds, not machine-learning predictions or a claim of regulatory compliance.

## Why this project is different

Instead of a generic CRUD app, ForgeGuard models a real operational workflow: measurement ingestion → deterministic analysis → incident creation → maintenance guidance → incident history and summary. The domain is especially relevant to electrical/electronics and industrial automation roles.

## Current MVP

- Java 21 and Spring Boot REST API
- Immutable domain records and Bean Validation
- Explainable rule engine for voltage sag, voltage swell, frequency deviation and harmonic distortion
- Concurrent in-memory incident history with a bounded retention limit
- Summary endpoint and health endpoint
- JUnit 5 tests
- Docker image and GitHub Actions CI

## Architecture

```text
Client / simulator
       |
       v
POST /api/v1/samples
       |
       v
PowerQualityController  -- request validation
       |
       v
IncidentService         -- bounded concurrent incident history
       |
       v
PowerQualityAnalyzer   -- deterministic, explainable rules
       |
       v
Incident response + GET /incidents + GET /summary
```

## Run locally

Requirements: JDK 21 and Maven 3.9+.

```bash
mvn spring-boot:run
```

The API starts at `http://localhost:8080`.

### Submit a sample

```bash
curl -X POST http://localhost:8080/api/v1/samples \
  -H 'Content-Type: application/json' \
  -d '{"timestamp":"2026-12-15T10:00:00Z","voltageRms":195,"currentRms":12.5,"frequencyHz":50.0,"thdPercent":3.2}'
```

### Read incidents and summary

```bash
curl http://localhost:8080/api/v1/incidents
curl http://localhost:8080/api/v1/summary
curl http://localhost:8080/actuator/health
```

### Run tests

```bash
mvn clean verify
```

### Build and run with Docker

```bash
docker build -t forgeguard-java .
docker run --rm -p 8080:8080 forgeguard-java
```

## Demo rule thresholds

| Rule | Demo condition | Classification |
|---|---|---|
| Voltage sag | RMS voltage < 207 V | WARNING |
| Voltage swell | RMS voltage > 253 V | CRITICAL |
| Frequency deviation | Frequency outside 49.5–50.5 Hz | WARNING |
| Harmonic distortion | THD > 8% | WARNING |

These values are deliberately visible and easy to change. Real deployments must configure thresholds for the applicable supply, equipment, measurement method and standards. This demo does not certify equipment or replace a qualified electrical engineer.

## Roadmap

- [ ] Persist incidents in PostgreSQL with Flyway migrations
- [ ] Add CSV waveform import and RMS calculation from raw samples
- [ ] Add rolling-window statistics and event correlation
- [ ] Add simulator using ScheduledExecutorService and bounded BlockingQueue
- [ ] Add configurable rule profiles and severity scoring
- [ ] Add React dashboard with trend charts and incident timeline
- [ ] Add authentication, role-based access and audit trail
- [ ] Add integration tests with Testcontainers and API documentation

## Interview talking points

Be ready to explain why the domain objects are immutable records, why the event history uses a concurrent deque, how the analyzer remains deterministic, how multiple rules can trigger for one sample, why thresholds are configuration rather than hard-coded truth, and how you would replace in-memory storage with a transactional repository.

## License

MIT — see [LICENSE](LICENSE).
