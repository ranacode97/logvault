package com.logvault.repository;

import com.logvault.model.Alert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findTop20ByOrderByFiredAtDesc();
    long countByAcknowledgedFalse();
}
