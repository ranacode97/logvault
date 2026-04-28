package com.logvault.service;

import com.logvault.model.LogEntry.Severity;
import com.logvault.model.LogSource.SourceType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Classifies a parsed log message into a Severity level.
 *
 * Design: rule-based strategy pattern.
 *
 *   - Each source type has its own keyword rules.
 *   - Rules are checked in order: CRITICAL → ERROR → WARN → INFO (default).
 *   - First match wins.
 *
 * Interview talking point:
 *   "The classifier is a pure stateless function — (sourceType, message) → Severity.
 *    No dependencies, no side effects. Trivial to unit test and safe to call
 *    from multiple threads without any synchronisation."
 */
@Component
public class LogClassifier {

    private static final Map<SourceType, List<Rule>> RULES = Map.of(

        SourceType.NGINX, List.of(
            new Rule(Severity.CRITICAL, List.of("ddos", "ssl certificate expired")),
            new Rule(Severity.ERROR,    List.of("502", "503", "504", "timeout", "connection refused", "upstream")),
            new Rule(Severity.WARN,     List.of("slow response", "rate limit", "expires in"))
        ),

        SourceType.JAVA_APP, List.of(
            new Rule(Severity.CRITICAL, List.of("outofmemoryerror", "circuit breaker open")),
            new Rule(Severity.ERROR,    List.of("exception", "error", "failed", "cannot deserialize")),
            new Rule(Severity.WARN,     List.of("warn", "82%", "78%", "ambiguous"))
        ),

        SourceType.POSTGRES, List.of(
            new Rule(Severity.CRITICAL, List.of("panic", "disk full", "shut down")),
            new Rule(Severity.ERROR,    List.of("fatal", "deadlock", "does not exist", "connection refused")),
            new Rule(Severity.WARN,     List.of("slow query", "lock wait", "idle connection"))
        )
    );

    public Severity classify(SourceType sourceType, String message) {
        String lower = message.toLowerCase();
        List<Rule> rules = RULES.getOrDefault(sourceType, List.of());

        for (Rule rule : rules) {
            if (rule.matches(lower)) {
                return rule.severity();
            }
        }

        return Severity.INFO;
    }

    private record Rule(Severity severity, List<String> keywords) {
        boolean matches(String message) {
            return keywords.stream().anyMatch(message::contains);
        }
    }
}
