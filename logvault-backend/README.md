# LogVault

Real-time log aggregation and classification platform — Java 21 + Spring Boot 3.2.

## Sources

| Source     | Type        |
|------------|-------------|
| Nginx      | Web server  |
| Java App   | Application |
| PostgreSQL | Database    |

## Pipeline

```
[Source] → POST /api/v1/ingest/{id}
                    │
           ┌────────▼────────────┐
           │  Stage 1: PARSE     │  strip timestamps & noise
           │  Stage 2: CLASSIFY  │  keyword rules → severity
           │  Stage 3: ALERT     │  fire if ERROR or CRITICAL
           └─────────────────────┘
                    │
           ┌────────▼────────┐
           │  H2 / Postgres  │
           └─────────────────┘
```

## Running

```bash
mvn spring-boot:run
# API:        http://localhost:8080/api/v1
# H2 console: http://localhost:8080/h2-console
```

The simulator generates one log entry per second automatically — no real sources needed.

## API

```
GET  /api/v1/sources                        List sources
POST /api/v1/sources                        Register source
POST /api/v1/ingest/{sourceId}              Push a raw log line
GET  /api/v1/entries?severity=ERROR&limit=50 Search entries
GET  /api/v1/alerts                         Recent alerts
GET  /api/v1/dashboard                      Summary stats
```

## Example

```bash
curl -X POST http://localhost:8080/api/v1/ingest/1 \
  -H "Content-Type: application/json" \
  -d '{"message": "GET /api/users 502 Bad Gateway"}'

# { "entryId": 42, "severity": "ERROR", "parsed": "GET /api/users 502 Bad Gateway" }
```

## Tests

```bash
mvn test
```

11 unit tests — all pure, no Spring context, run in milliseconds.
Covers all 3 sources, INFO fallback (parameterized), and `isAlertWorthy()`.

## Key Design Decisions

**LogClassifier is a pure function** — `(SourceType, message) → Severity`. No dependencies,
no side effects. Stateless and thread-safe with zero synchronisation needed.

**Pipeline stages are separate methods** — `parse()`, `classify()`, `fireAlert()`.
Single responsibility. Easy to change one without touching the others.

**`isAlertWorthy()` lives on the model** — business logic on the entity keeps
service code clean and the rule easy to find.
