package com.logvault;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * LogVault — Real-time log aggregation and classification platform.
 *
 * Three log sources (Nginx, Java App, PostgreSQL) feed into
 * a three-stage pipeline: PARSE → CLASSIFY → ALERT.
 */
@SpringBootApplication
@EnableScheduling
public class LogVaultApplication {
    public static void main(String[] args) {
        SpringApplication.run(LogVaultApplication.class, args);
    }
}
