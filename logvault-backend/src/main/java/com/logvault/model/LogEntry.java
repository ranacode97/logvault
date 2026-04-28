package com.logvault.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * A single log entry after being processed by the pipeline.
 *
 * Pipeline stages:
 *   1. PARSE      — raw string → structured fields
 *   2. CLASSIFY   — assign Severity based on rules
 *   3. ALERT      — if severity >= ERROR, an Alert is created
 */
@Entity
@Table(name = "log_entries", indexes = {
    @Index(name = "idx_severity",  columnList = "severity"),
    @Index(name = "idx_source_id", columnList = "source_id"),
    @Index(name = "idx_timestamp", columnList = "timestamp")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_id", nullable = false)
    private LogSource source;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String rawMessage;

    @Column(columnDefinition = "TEXT")
    private String parsedMessage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity;

    @Builder.Default
    private Instant timestamp = Instant.now();

    @Builder.Default
    private boolean processed = false;

    public enum Severity {
        INFO, WARN, ERROR, CRITICAL;

        /** Business logic on the model — keeps service code clean. */
        public boolean isAlertWorthy() {
            return this == ERROR || this == CRITICAL;
        }
    }
}
