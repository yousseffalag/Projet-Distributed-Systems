package com.falag.youssef.notificationservice.entities;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "client_notifications", indexes = {
        @Index(name = "idx_notification_owner_created", columnList = "client_subject, created_at")
}, uniqueConstraints = @UniqueConstraint(name = "uk_notification_event_id", columnNames = "event_id"))
public class ClientNotification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, length = 36)
    private String eventId;

    @Column(nullable = false, length = 36)
    private String reference;

    @Column(name = "client_subject", nullable = false, length = 200)
    private String clientSubject;

    @Column(nullable = false, length = 20)
    private String decision;

    @Column(nullable = false, length = 1200)
    private String message;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ClientNotification() {
    }

    public ClientNotification(String eventId, String reference, String clientSubject, String decision,
                              String message, Instant createdAt) {
        this.eventId = eventId;
        this.reference = reference;
        this.clientSubject = clientSubject;
        this.decision = decision;
        this.message = message;
        this.createdAt = createdAt;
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

    public String getDecision() {
        return decision;
    }

    public String getMessage() {
        return message;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
