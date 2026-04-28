package com.logvault.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Fired by the pipeline when a log entry has severity ERROR or CRITICAL.
 * Append-only — alerts are never modified after creation.
 */
@Entity
@Table(name = "alerts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "log_entry_id", nullable = false)
    private LogEntry logEntry;

    @Column(nullable = false)
    private String sourceName;

    @Enumerated(EnumType.STRING)
    private LogEntry.Severity severity;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Builder.Default
    private Instant firedAt = Instant.now();

    @Builder.Default
    private boolean acknowledged = false;
}
