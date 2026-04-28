package com.logvault.config;

import com.logvault.model.LogSource;
import com.logvault.model.LogSource.SourceType;
import com.logvault.repository.LogSourceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final LogSourceRepository sourceRepo;

    @Override
    public void run(String... args) {
        if (sourceRepo.count() > 0) return;

        List<LogSource> sources = List.of(
            LogSource.builder().name("Nginx").type(SourceType.NGINX)
                .healthPercent(97).lastReceivedAt(Instant.now()).build(),
            LogSource.builder().name("Java App").type(SourceType.JAVA_APP)
                .healthPercent(88).lastReceivedAt(Instant.now()).build(),
            LogSource.builder().name("PostgreSQL").type(SourceType.POSTGRES)
                .healthPercent(74).lastReceivedAt(Instant.now()).build()
        );

        sourceRepo.saveAll(sources);
        log.info("Seeded {} log sources", sources.size());
    }
}

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, Object>> notFound(NoSuchElementException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Not found", "message", e.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> badRequest(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Bad request", "message", e.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> serverError(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Internal server error"));
    }
}
