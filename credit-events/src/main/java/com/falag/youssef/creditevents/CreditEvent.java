package com.falag.youssef.creditevents;

import java.math.BigDecimal;
import java.time.Instant;

public record CreditEvent(
        String eventId,
        String eventType,
        String reference,
        String clientSubject,
        String actorSubject,
        BigDecimal amount,
        int durationMonths,
        String channel,
        String status,
        String decisionReason,
        Instant occurredAt) {
}
