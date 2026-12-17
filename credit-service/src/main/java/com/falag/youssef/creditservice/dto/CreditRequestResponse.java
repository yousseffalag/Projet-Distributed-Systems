package com.falag.youssef.creditservice.dto;

import com.falag.youssef.creditservice.entities.CreditRequest;
import com.falag.youssef.creditservice.model.CreditChannel;
import com.falag.youssef.creditservice.model.CreditStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record CreditRequestResponse(
        String reference,
        String clientSubject,
        BigDecimal amount,
        int durationMonths,
        CreditChannel channel,
        CreditStatus status,
        String decisionReason,
        String decidedBy,
        Instant createdAt,
        Instant decidedAt) {
    public static CreditRequestResponse from(CreditRequest request) {
        return new CreditRequestResponse(request.getReference(), request.getClientSubject(),
                request.getAmount(), request.getDurationMonths(),
                request.getChannel(), request.getStatus(), request.getDecisionReason(),
                request.getDecidedBy(), request.getCreatedAt(), request.getDecidedAt());
    }
}
