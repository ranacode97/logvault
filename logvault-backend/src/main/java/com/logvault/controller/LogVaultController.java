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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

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

        Map<String, Object> response = new HashMap<>();
        response.put("entryId",  entry.getId());
        response.put("severity", entry.getSeverity());
        response.put("parsed",   entry.getParsedMessage());
        return ResponseEntity.status(202).body(response);
    }

    @GetMapping("/entries")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> entries(
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) Long sourceId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "50") int limit) {

        Severity sevEnum = (severity != null) ? Severity.valueOf(severity.toUpperCase()) : null;

        List<LogEntry> results = em.createQuery("""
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
                .getResultList();

        List<Map<String, Object>> response = new ArrayList<>();
        for (LogEntry e : results) {
            Map<String, Object> row = new HashMap<>();
            row.put("id",        e.getId());
            row.put("source",    e.getSource().getName());
            row.put("severity",  e.getSeverity());
            row.put("message",   e.getParsedMessage());
            row.put("timestamp", e.getTimestamp().toString());
            response.add(row);
        }
        return response;
    }

    @GetMapping("/alerts")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> recentAlerts() {
        List<Alert> alerts = em.createQuery(
                "SELECT a FROM Alert a ORDER BY a.firedAt DESC", Alert.class)
                .setMaxResults(20)
                .getResultList();

        List<Map<String, Object>> response = new ArrayList<>();
        for (Alert a : alerts) {
            Map<String, Object> row = new HashMap<>();
            row.put("id",           a.getId());
            row.put("source",       a.getSourceName());
            row.put("severity",     a.getSeverity());
            row.put("message",      a.getMessage());
            row.put("firedAt",      a.getFiredAt().toString());
            row.put("acknowledged", a.isAcknowledged());
            response.add(row);
        }
        return response;
    }

    @GetMapping("/dashboard")
    @Transactional(readOnly = true)
    public Map<String, Object> dashboard() {
        long total  = em.createQuery("SELECT COUNT(e) FROM LogEntry e", Long.class).getSingleResult();
        long alerts = em.createQuery("SELECT COUNT(a) FROM Alert a WHERE a.acknowledged = false", Long.class).getSingleResult();

        Map<String, Object> response = new HashMap<>();
        response.put("totalEntries",         total);
        response.put("countByInfo",          countBySev(Severity.INFO));
        response.put("countByWarn",          countBySev(Severity.WARN));
        response.put("countByError",         countBySev(Severity.ERROR));
        response.put("countByCritical",      countBySev(Severity.CRITICAL));
        response.put("unacknowledgedAlerts", alerts);
        response.put("sources",              sourceRepo.findAll());
        return response;
    }

    private long countBySev(Severity s) {
        return em.createQuery("SELECT COUNT(e) FROM LogEntry e WHERE e.severity = :s", Long.class)
                .setParameter("s", s).getSingleResult();
    }

    @Data
    public static class CreateSourceRequest {
        @NotBlank private String name;
        @NotBlank private String type;
    }

    @Data
    public static class IngestRequest {
        @NotBlank private String message;
    }
}
