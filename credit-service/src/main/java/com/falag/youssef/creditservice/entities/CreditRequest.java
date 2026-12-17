package com.falag.youssef.creditservice.entities;

import com.falag.youssef.creditservice.model.CreditChannel;
import com.falag.youssef.creditservice.model.CreditStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "credit_requests", indexes = {
        @Index(name = "idx_credit_owner_created", columnList = "client_subject, created_at"),
        @Index(name = "idx_credit_created_status", columnList = "created_at, status")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_credit_reference", columnNames = "reference"),
        @UniqueConstraint(name = "uk_credit_client_idempotency", columnNames = {"client_subject", "idempotency_key"})
})
public class CreditRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private long version;

    @Column(nullable = false, length = 36)
    private String reference;

    @Column(name = "client_subject", nullable = false, length = 200)
    private String clientSubject;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @Column(name = "duration_months", nullable = false)
    private int durationMonths;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CreditChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CreditStatus status;

    @Column(name = "decision_reason", length = 1000)
    private String decisionReason;

    @Column(name = "decided_by", length = 200)
    private String decidedBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "decided_at")
    private Instant decidedAt;

    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;

    protected CreditRequest() {
    }

    public CreditRequest(String reference, String clientSubject, BigDecimal amount, int durationMonths,
                         CreditChannel channel, String idempotencyKey, Instant createdAt) {
        this.reference = reference;
        this.clientSubject = clientSubject;
        this.amount = amount;
        this.durationMonths = durationMonths;
        this.channel = channel;
        this.status = CreditStatus.PENDING;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = createdAt;
    }

    public void decide(CreditStatus decision, String reason, String decidedBy, Instant decidedAt) {
        this.status = decision;
        this.decisionReason = reason;
        this.decidedBy = decidedBy;
        this.decidedAt = decidedAt;
    }

    public Long getId() {
        return id;
    }

    public String getReference() {
        return reference;
    }

    public String getClientSubject() {
        return clientSubject;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public CreditChannel getChannel() {
        return channel;
    }

    public CreditStatus getStatus() {
        return status;
    }

    public String getDecisionReason() {
        return decisionReason;
    }

    public String getDecidedBy() {
        return decidedBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }
}
