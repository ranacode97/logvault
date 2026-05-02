package com.logvault.repository;

import com.logvault.model.LogEntry;
import com.logvault.model.LogEntry.Severity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LogEntryRepository extends JpaRepository<LogEntry, Long> {

    @Query("""
        SELECT e FROM LogEntry e
        WHERE (:sourceId IS NULL OR e.source.id = :sourceId)
          AND (:severity  IS NULL OR e.severity  = :severity)
          AND (:search    IS NULL OR LOWER(e.parsedMessage) LIKE LOWER(CONCAT('%',:search,'%')))
        ORDER BY e.timestamp DESC
        """)
    List<LogEntry> search(
            @Param("sourceId") Long sourceId,
            @Param("severity") Severity severity,
            @Param("search") String search);

    long countBySeverity(Severity severity);
}
