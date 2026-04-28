package com.logvault.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.Instant;

/**
 * Represents a system that sends logs into LogVault.
 * Each source has its own log format — parsing is handled
 * per source type inside LogPipelineService.
 */
@Entity
@Table(name = "log_sources")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogSource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SourceType type;

    @Builder.Default
    private boolean active = true;

    @Builder.Default
    private int healthPercent = 100;

    @Builder.Default
    private long totalEntries = 0L;

    @Builder.Default
    private Instant createdAt = Instant.now();

    private Instant lastReceivedAt;

    public enum SourceType {
        NGINX, JAVA_APP, POSTGRES
    }
}
