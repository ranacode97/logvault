# LogVault — React Frontend

React 18 + plain JavaScript frontend for the LogVault log aggregation platform.

## Stack

| Tool           | Purpose              |
|----------------|----------------------|
| React 18       | UI framework         |
| Vite           | Dev server + build   |
| DM Sans        | UI font              |
| JetBrains Mono | Log feed font        |

No TypeScript, no CSS framework — plain JSX with inline styles.

## Running

```bash
# 1. Start the Spring Boot backend first
cd ../logvault && mvn spring-boot:run

# 2. Start the frontend
cd logvault-frontend
npm install
npm run dev
# → http://localhost:5173
```

Vite proxies `/api/*` to `localhost:8080` — no CORS config needed.

## Project structure

```
src/
  api/
    client.js          — all fetch calls to Spring Boot
  hooks/
    usePolling.js      — polls an async function on an interval
  components/
    SeverityBar.jsx    — INFO/WARN/ERROR/CRITICAL filter pills
    SourcePanel.jsx    — source cards with health bars
    PipelineSteps.jsx  — pipeline stage counters
    LogFeed.jsx        — dark terminal log feed
    AlertBanner.jsx    — auto-dismissing alert notification
  App.jsx              — root component
  main.jsx             — entry point
```

## Key talking points

**`usePolling` custom hook** — wraps `setInterval` with proper cleanup.
Uses a `ref` to avoid calling `setState` on an unmounted component.

**All API calls in `client.js`** — one file owns the backend contract.
If an endpoint changes, only one file changes.

**No TypeScript** — plain React JSX, easy to read and explain.
