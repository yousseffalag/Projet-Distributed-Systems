package com.falag.youssef.auditservice.dto;

import com.falag.youssef.auditservice.entities.CreditAuditEntry;

import java.math.BigDecimal;
import java.time.Instant;

public record CreditAuditResponse(
        String eventId,
        String reference,
        String eventType,
        String clientSubject,
        String actorSubject,
        BigDecimal amount,
        int durationMonths,
        String channel,
        String status,
        String decisionReason,
        Instant occurredAt) {
    public static CreditAuditResponse from(CreditAuditEntry entry) {
        return new CreditAuditResponse(entry.getEventId(), entry.getReference(), entry.getEventType(),
                entry.getClientSubject(), entry.getActorSubject(), entry.getAmount(),
                entry.getDurationMonths(), entry.getChannel(), entry.getStatus(),
                entry.getDecisionReason(), entry.getOccurredAt());
    }
}
