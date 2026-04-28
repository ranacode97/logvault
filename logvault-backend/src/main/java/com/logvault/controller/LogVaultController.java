package com.logvault.controller;

import com.logvault.model.*;
import com.logvault.model.LogEntry.Severity;
import com.logvault.repository.LogSourceRepository;
import com.logvault.service.LogPipelineService;
import jakarta.persistence.EntityManager;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * REST API for LogVault.
 *
 * GET  /api/v1/sources                 — list all sources
 * POST /api/v1/sources                 — register a new source
 * POST /api/v1/ingest/{sourceId}       — push a raw log line
 * GET  /api/v1/entries                 — search/filter entries
 * GET  /api/v1/alerts                  — recent alerts
 * GET  /api/v1/dashboard               — summary stats
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
@Transactional
public class LogVaultController {

    private final LogSourceRepository sourceRepo;
    private final LogPipelineService pipeline;
    private final EntityManager em;

    @GetMapping("/sources")
    @Transactional(readOnly = true)
    public List<LogSource> listSources() {
        return sourceRepo.findAll();
    }

    @PostMapping("/sources")
    public ResponseEntity<LogSource> createSource(@RequestBody CreateSourceRequest req) {
        LogSource source = LogSource.builder()
                .name(req.getName())
                .type(LogSource.SourceType.valueOf(req.getType().toUpperCase()))
                .build();
        return ResponseEntity.status(201).body(sourceRepo.save(source));
    }

    @PostMapping("/ingest/{sourceId}")
    public ResponseEntity<Map<String, Object>> ingest(
            @PathVariable Long sourceId,
            @RequestBody IngestRequest req) {

        LogSource source = sourceRepo.findById(sourceId)
                .orElseThrow(() -> new NoSuchElementException("Source not found: " + sourceId));

        LogEntry entry = pipeline.ingest(source, req.getMessage());

        return ResponseEntity.status(202).body(Map.of(
                "entryId",  entry.getId(),
                "severity", entry.getSeverity(),
                "parsed",   entry.getParsedMessage()
        ));
    }

    @GetMapping("/entries")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> entries(
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) Long sourceId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "50") int limit) {

        Severity sevEnum = (severity != null) ? Severity.valueOf(severity.toUpperCase()) : null;

        return em.createQuery("""
            SELECT e FROM LogEntry e
            WHERE (:sourceId IS NULL OR e.source.id = :sourceId)
              AND (:severity  IS NULL OR e.severity  = :severity)
              AND (:search    IS NULL OR LOWER(e.parsedMessage) LIKE LOWER(CONCAT('%',:search,'%')))
            ORDER BY e.timestamp DESC
            """, LogEntry.class)
                .setParameter("sourceId", sourceId)
                .setParameter("severity", sevEnum)
                .setParameter("search", search)
                .setMaxResults(Math.min(limit, 200))
                .getResultList()
                .stream()
                .map(e -> Map.<String, Object>of(
                        "id",        e.getId(),
                        "source",    e.getSource().getName(),
                        "severity",  e.getSeverity(),
                        "message",   e.getParsedMessage(),
                        "timestamp", e.getTimestamp().toString()
                )).toList();
    }

    @GetMapping("/alerts")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> recentAlerts() {
        return em.createQuery(
                "SELECT a FROM Alert a ORDER BY a.firedAt DESC", Alert.class)
                .setMaxResults(20)
                .getResultList()
                .stream()
                .map(a -> Map.<String, Object>of(
                        "id",           a.getId(),
                        "source",       a.getSourceName(),
                        "severity",     a.getSeverity(),
                        "message",      a.getMessage(),
                        "firedAt",      a.getFiredAt().toString(),
                        "acknowledged", a.isAcknowledged()
                )).toList();
    }

    @GetMapping("/dashboard")
    @Transactional(readOnly = true)
    public Map<String, Object> dashboard() {
        long total = em.createQuery("SELECT COUNT(e) FROM LogEntry e", Long.class).getSingleResult();
        long alerts = em.createQuery("SELECT COUNT(a) FROM Alert a WHERE a.acknowledged = false", Long.class).getSingleResult();

        return Map.of(
                "totalEntries",         total,
                "countByInfo",          countBySev(Severity.INFO),
                "countByWarn",          countBySev(Severity.WARN),
                "countByError",         countBySev(Severity.ERROR),
                "countByCritical",      countBySev(Severity.CRITICAL),
                "unacknowledgedAlerts", alerts,
                "sources",              sourceRepo.findAll()
        );
    }

    private long countBySev(Severity s) {
        return em.createQuery("SELECT COUNT(e) FROM LogEntry e WHERE e.severity = :s", Long.class)
                .setParameter("s", s).getSingleResult();
    }

    @Data public static class CreateSourceRequest {
        @NotBlank private String name;
        @NotBlank private String type;
    }

    @Data public static class IngestRequest {
        @NotBlank private String message;
    }
}
