package com.pinmarket.repository;

import com.pinmarket.domain.VerificationAuditLog;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VerificationAuditLogRepository
        extends JpaRepository<VerificationAuditLog, String> {

    @EntityGraph(attributePaths = {"user", "actor"})
    List<VerificationAuditLog> findTop200ByOrderByCreatedAtDesc();
}
