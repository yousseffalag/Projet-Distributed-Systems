package com.falag.youssef.auditservice.entities;

import com.falag.youssef.creditevents.CreditEvent;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "credit_audit_entries", indexes =
        @Index(name = "idx_credit_audit_reference_time", columnList = "reference, occurred_at"),
        uniqueConstraints = @UniqueConstraint(name = "uk_credit_audit_event_id", columnNames = "event_id"))
public class CreditAuditEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, length = 36)
    private String eventId;

    @Column(nullable = false, length = 36)
    private String reference;

    @Column(name = "client_subject", nullable = false, length = 200)
    private String clientSubject;

    @Column(name = "actor_subject", nullable = false, length = 200)
    private String actorSubject;

    @Column(name = "event_type", nullable = false, length = 40)
    private String eventType;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @Column(name = "duration_months", nullable = false)
    private int durationMonths;

    @Column(nullable = false, length = 20)
    private String channel;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "decision_reason", length = 1000)
    private String decisionReason;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected CreditAuditEntry() {
    }

    public CreditAuditEntry(CreditEvent event) {
        this.eventId = event.eventId();
        this.reference = event.reference();
        this.clientSubject = event.clientSubject();
        this.actorSubject = event.actorSubject();
        this.eventType = event.eventType();
        this.amount = event.amount();
        this.durationMonths = event.durationMonths();
        this.channel = event.channel();
        this.status = event.status();
        this.decisionReason = event.decisionReason();
        this.occurredAt = event.occurredAt();
    }

    public Long getId() {
        return id;
    }

    public String getEventId() {
        return eventId;
    }

    public String getReference() {
        return reference;
    }

    public String getClientSubject() {
        return clientSubject;
    }

    public String getActorSubject() {
        return actorSubject;
    }

    public String getEventType() {
        return eventType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public String getChannel() {
        return channel;
    }

    public String getStatus() {
        return status;
    }

    public String getDecisionReason() {
        return decisionReason;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
