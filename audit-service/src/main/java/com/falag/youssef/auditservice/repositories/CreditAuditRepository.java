package com.falag.youssef.auditservice.repositories;

import com.falag.youssef.auditservice.entities.CreditAuditEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreditAuditRepository extends JpaRepository<CreditAuditEntry, Long> {
    boolean existsByEventId(String eventId);

    List<CreditAuditEntry> findAllByReferenceOrderByOccurredAtAsc(String reference);
}
