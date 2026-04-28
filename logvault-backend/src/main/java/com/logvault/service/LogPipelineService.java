package com.logvault.service;

import com.logvault.model.*;
import com.logvault.model.LogEntry.Severity;
import com.logvault.repository.LogSourceRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Runs the three-stage log ingestion pipeline:
 *
 *   Stage 1 — PARSE:    extract a clean message from the raw log string
 *   Stage 2 — CLASSIFY: assign INFO / WARN / ERROR / CRITICAL
 *   Stage 3 — ALERT:    persist an Alert if severity is ERROR or CRITICAL
 *
 * A scheduler generates realistic log entries every second so the
 * dashboard always has live data without needing real sources connected.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LogPipelineService {

    private final LogClassifier classifier;
    private final LogSourceRepository sourceRepo;
    private final EntityManager em;

    // ─── Public entry point ───────────────────────────────────────────────────

    @Transactional
    public LogEntry ingest(LogSource source, String rawMessage) {
        // Stage 1: Parse
        String parsedMessage = parse(rawMessage);

        // Stage 2: Classify
        Severity severity = classifier.classify(source.getType(), parsedMessage);

        LogEntry entry = LogEntry.builder()
                .source(source)
                .rawMessage(rawMessage)
                .parsedMessage(parsedMessage)
                .severity(severity)
                .build();

        em.persist(entry);

        // Stage 3: Alert
        if (severity.isAlertWorthy()) {
            fireAlert(entry, source);
        }

        entry.setProcessed(true);
        source.setTotalEntries(source.getTotalEntries() + 1);
        source.setLastReceivedAt(Instant.now());

        log.debug("Pipeline done — source={} severity={}", source.getName(), severity);
        return entry;
    }

    // ─── Stage implementations ────────────────────────────────────────────────

    /**
     * Stage 1: Strip timestamps, log-level tokens, and thread names
     * to produce a clean searchable message.
     */
    private String parse(String raw) {
        return raw
                .replaceAll("^\\d{4}-\\d{2}-\\d{2}[T ]\\d{2}:\\d{2}:\\d{2}(\\.\\d+)?\\s*", "")
                .replaceAll("^\\[?(INFO|WARN|WARNING|ERROR|CRITICAL|DEBUG|FATAL)]?\\s*", "")
                .replaceAll("^\\[.*?]\\s*", "")
                .trim();
    }

    /** Stage 3: Create an immutable Alert record. */
    private void fireAlert(LogEntry entry, LogSource source) {
        Alert alert = Alert.builder()
                .logEntry(entry)
                .sourceName(source.getName())
                .severity(entry.getSeverity())
                .message(entry.getParsedMessage())
                .build();
        em.persist(alert);
        log.warn("ALERT — source={} severity={} msg={}",
                source.getName(), entry.getSeverity(), entry.getParsedMessage());
    }

    // ─── Simulator ────────────────────────────────────────────────────────────

    private static final List<String> SAMPLE_LOGS = List.of(
        "GET /api/users 200 12ms",
        "POST /api/auth 200 45ms",
        "GET /api/data 502 Bad Gateway",
        "DDoS detected: 12,000 req/s from 45.33.32.156",
        "INFO IngestionPipelineService: job JOB-204 started",
        "ERROR NullPointerException at LogParser.parse():88",
        "WARN DB connection pool at 82% capacity",
        "CRITICAL OutOfMemoryError: Java heap space",
        "autovacuum: table log_entries processed 4200 rows",
        "FATAL: could not write to file pg_wal — disk full",
        "WARN slow query 2840ms: SELECT * FROM log_entries",
        "connection received: host=app port=54312",
        "ERROR deadlock detected on relation log_entries",
        "GET /health 200 2ms",
        "idle connection count: 48 of max 50"
    );

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void simulate() {
        List<LogSource> sources = sourceRepo.findByActiveTrue();
        if (sources.isEmpty()) return;

        LogSource source = sources.get((int)(Math.random() * sources.size()));
        String raw = SAMPLE_LOGS.get((int)(Math.random() * SAMPLE_LOGS.size()));

        try {
            ingest(source, raw);
        } catch (Exception e) {
            log.error("Simulator error: {}", e.getMessage());
        }
    }
}
