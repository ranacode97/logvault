package com.logvault.config;

import com.logvault.model.LogSource;
import com.logvault.model.LogSource.SourceType;
import com.logvault.repository.LogSourceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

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
