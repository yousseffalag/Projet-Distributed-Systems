package com.falag.youssef.creditservice.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "credit_event_outbox")
public class CreditEventOutbox {
    @Id
    @Column(name = "event_id", length = 36)
    private String eventId;

    @Column(nullable = false, length = 100)
    private String topic;

    @Column(nullable = false, length = 36)
    private String eventKey;

    @Column(nullable = false, columnDefinition = "CLOB")
    private String payload;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant deliveredAt;

    protected CreditEventOutbox() {
    }

    public CreditEventOutbox(String eventId, String topic, String eventKey, String payload, Instant createdAt) {
        this.eventId = eventId;
        this.topic = topic;
        this.eventKey = eventKey;
        this.payload = payload;
        this.createdAt = createdAt;
    }

    public String getEventId() {
        return eventId;
    }

    public String getTopic() {
        return topic;
    }

    public String getEventKey() {
        return eventKey;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getDeliveredAt() {
        return deliveredAt;
    }

    public void markDelivered(Instant deliveredAt) {
        this.deliveredAt = deliveredAt;
    }
}
