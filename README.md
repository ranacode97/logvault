# LogVault

A real-time log aggregation and classification platform built with Java Spring Boot and React. I built this to practice full-stack development and get familiar with building data pipelines — concepts I find genuinely interesting to work on.

![LogVault Dashboard](dashboard.png)

## What it does

LogVault collects logs from multiple sources, runs them through a processing pipeline, and displays everything in a live dashboard. The idea is that different systems (a web server, a Java application, a database) all produce logs in different formats — LogVault brings them into one place and makes sense of them.

The three log sources are:
- **Nginx** — web server access and error logs
- **Java App** — application-level logs including exceptions and warnings
- **PostgreSQL** — database logs including slow queries and errors

Each log entry goes through a three-stage pipeline:
1. **Parse** — strips out timestamps, thread names, and log-level prefixes to produce a clean message
2. **Classify** — applies keyword rules to assign a severity: INFO, WARN, ERROR, or CRITICAL
3. **Alert** — if the severity is ERROR or CRITICAL, an alert is persisted and shown in the UI

## Tech stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3.2, Spring Data JPA (Hibernate) |
| Database | H2 in-memory |
| Frontend | React 18, Vite |
| Build | Maven |

## Project structure

```
logvault-backend/
  src/main/java/com/logvault/
    model/          — LogSource, LogEntry, Alert entities
    repository/     — JPA repositories
    service/
      LogClassifier.java       — rule-based severity classifier
      LogPipelineService.java  — the 3-stage pipeline + scheduler
    controller/     — REST API
    config/         — data seeder, exception handler
  src/test/         — unit tests for LogClassifier

logvault-frontend/
  src/
    api/client.js         — all API calls to Spring Boot
    hooks/usePolling.js   — polling hook with cleanup
    components/
      SeverityBar.jsx     — severity filter pills
      SourcePanel.jsx     — source cards with health bars
      PipelineSteps.jsx   — pipeline stage counters
      LogFeed.jsx         — live log feed with search and pause
      AlertBanner.jsx     — alert notifications
    App.jsx               — root component
```

## Running locally

**Backend**
```bash
cd logvault-backend
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home
mvn spring-boot:run
# Runs on http://localhost:8080
```

**Frontend**
```bash
cd logvault-frontend
npm install
npm run dev
# Runs on http://localhost:5173
```

The backend has a built-in scheduler that generates realistic log entries every second so there's always live data to see. No external services or accounts needed.

## API endpoints

```
GET  /api/v1/sources                     List all log sources
POST /api/v1/ingest/{sourceId}           Push a raw log line
GET  /api/v1/entries?severity=ERROR      Search and filter entries
GET  /api/v1/alerts                      Recent alerts
GET  /api/v1/dashboard                   Summary stats
```

## Design decisions

**LogClassifier is a pure stateless component.** It takes a source type and a message and returns a severity — no database calls, no Spring dependencies. This makes it completely isolated and easy to unit test without any mocking.

**Pipeline stages are separate methods.** `parse()`, `classify()`, and `fireAlert()` each have one job. If the classification rules change, only `LogClassifier` needs to be touched.

**`usePolling` custom hook.** On the frontend, I wrote a reusable hook that wraps `setInterval` with proper cleanup using a `ref` to avoid calling `setState` on unmounted components.

## Tests

```bash
mvn test
```

11 unit tests covering the classifier across all 3 source types, the INFO default fallback, and the `isAlertWorthy()` logic.
