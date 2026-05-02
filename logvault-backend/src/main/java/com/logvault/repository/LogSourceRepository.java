package com.logvault.repository;

import com.logvault.model.LogSource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LogSourceRepository extends JpaRepository<LogSource, Long> {
    Optional<LogSource> findByName(String name);
    List<LogSource> findByActiveTrue();
}
