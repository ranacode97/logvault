package com.logvault;

import com.logvault.model.LogEntry.Severity;
import com.logvault.model.LogSource.SourceType;
import com.logvault.service.LogClassifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for LogClassifier.
 *
 * Pure unit tests — no Spring context, no mocks.
 * The classifier is a stateless component so we just instantiate
 * and call it directly.
 */
class LogClassifierTest {

    private LogClassifier classifier;

    @BeforeEach
    void setup() {
        classifier = new LogClassifier();
    }

    // ─── Nginx ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Nginx: 502 Bad Gateway → ERROR")
    void nginx_502_isError() {
        assertThat(classifier.classify(SourceType.NGINX, "GET /api/data 502 Bad Gateway"))
                .isEqualTo(Severity.ERROR);
    }

    @Test
    @DisplayName("Nginx: DDoS detected → CRITICAL")
    void nginx_ddos_isCritical() {
        assertThat(classifier.classify(SourceType.NGINX, "DDoS detected: 12,000 req/s"))
                .isEqualTo(Severity.CRITICAL);
    }

    @Test
    @DisplayName("Nginx: slow response → WARN")
    void nginx_slowResponse_isWarn() {
        assertThat(classifier.classify(SourceType.NGINX, "GET /api/export 200 2340ms — slow response"))
                .isEqualTo(Severity.WARN);
    }

    @Test
    @DisplayName("Nginx: normal 200 → INFO")
    void nginx_normal_isInfo() {
        assertThat(classifier.classify(SourceType.NGINX, "GET /api/users 200 12ms"))
                .isEqualTo(Severity.INFO);
    }

    // ─── Java App ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Java App: OutOfMemoryError → CRITICAL")
    void javaApp_oom_isCritical() {
        assertThat(classifier.classify(SourceType.JAVA_APP, "OutOfMemoryError: Java heap space"))
                .isEqualTo(Severity.CRITICAL);
    }

    @Test
    @DisplayName("Java App: NullPointerException → ERROR")
    void javaApp_npe_isError() {
        assertThat(classifier.classify(SourceType.JAVA_APP, "NullPointerException at LogParser.parse():88"))
                .isEqualTo(Severity.ERROR);
    }

    @Test
    @DisplayName("Java App: connection pool warning → WARN")
    void javaApp_pool_isWarn() {
        assertThat(classifier.classify(SourceType.JAVA_APP, "DB connection pool at 82% capacity"))
                .isEqualTo(Severity.WARN);
    }

    // ─── PostgreSQL ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("Postgres: disk full → CRITICAL")
    void postgres_diskFull_isCritical() {
        assertThat(classifier.classify(SourceType.POSTGRES, "PANIC: could not write to file pg_wal — disk full"))
                .isEqualTo(Severity.CRITICAL);
    }

    @Test
    @DisplayName("Postgres: deadlock → ERROR")
    void postgres_deadlock_isError() {
        assertThat(classifier.classify(SourceType.POSTGRES, "ERROR: deadlock detected on relation log_entries"))
                .isEqualTo(Severity.ERROR);
    }

    @Test
    @DisplayName("Postgres: slow query → WARN")
    void postgres_slowQuery_isWarn() {
        assertThat(classifier.classify(SourceType.POSTGRES, "slow query 2840ms: SELECT * FROM log_entries"))
                .isEqualTo(Severity.WARN);
    }

    // ─── Default fallback ─────────────────────────────────────────────────────

    @ParameterizedTest(name = "{0}: normal message → INFO")
    @CsvSource({
        "NGINX,    GET /health 200 2ms",
        "JAVA_APP, Scheduled job completed successfully",
        "POSTGRES, autovacuum: processed 400 rows"
    })
    @DisplayName("Unmatched messages default to INFO")
    void unmatched_defaultsToInfo(String sourceType, String message) {
        assertThat(classifier.classify(SourceType.valueOf(sourceType.trim()), message.trim()))
                .isEqualTo(Severity.INFO);
    }

    // ─── isAlertWorthy ────────────────────────────────────────────────────────

    @Test
    @DisplayName("ERROR and CRITICAL trigger alerts; INFO and WARN do not")
    void alertWorthy() {
        assertThat(Severity.ERROR.isAlertWorthy()).isTrue();
        assertThat(Severity.CRITICAL.isAlertWorthy()).isTrue();
        assertThat(Severity.WARN.isAlertWorthy()).isFalse();
        assertThat(Severity.INFO.isAlertWorthy()).isFalse();
    }
}
