package com.logvault.repository;

import com.logvault.model.Alert;
import com.logvault.model.LogEntry;
import com.logvault.model.LogEntry.Severity;
import com.logvault.model.LogSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LogSourceRepository extends JpaRepository<LogSource, Long> {
    Optional<LogSource> findByName(String name);
    List<LogSource> findByActiveTrue();
}

interface LogEntryRepository extends JpaRepository<LogEntry, Long> {

    @Query("""
        SELECT e FROM LogEntry e
        WHERE (:sourceId IS NULL OR e.source.id = :sourceId)
          AND (:severity  IS NULL OR e.severity  = :severity)
          AND (:search    IS NULL OR LOWER(e.parsedMessage) LIKE LOWER(CONCAT('%',:search,'%')))
        ORDER BY e.timestamp DESC
        """)
    List<LogEntry> search(
            @Param("sourceId") Long sourceId,
            @Param("severity")  Severity severity,
            @Param("search")    String search);

    long countBySeverity(Severity severity);
}

interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findTop20ByOrderByFiredAtDesc();
    long countByAcknowledgedFalse();
}
