package com.falag.youssef.auditservice.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.falag.youssef.creditevents.CreditEvent;
import com.falag.youssef.creditevents.CreditTopics;
import com.falag.youssef.auditservice.entities.CreditAuditEntry;
import com.falag.youssef.auditservice.repositories.CreditAuditRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CreditAuditConsumer {
    private final ObjectMapper objectMapper;
    private final CreditAuditRepository auditRepository;

    public CreditAuditConsumer(ObjectMapper objectMapper, CreditAuditRepository auditRepository) {
        this.objectMapper = objectMapper;
        this.auditRepository = auditRepository;
    }

    @KafkaListener(topics = {CreditTopics.CREATED, CreditTopics.DECIDED},
            groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void consume(String payload) {
        try {
            CreditEvent event = objectMapper.readValue(payload, CreditEvent.class);
            if (event == null) {
                throw new IllegalArgumentException("Credit audit event is missing");
            }
            if (!CreditTopics.CREATED_EVENT.equals(event.eventType())
                    && !CreditTopics.DECIDED_EVENT.equals(event.eventType())) {
                throw new IllegalArgumentException("Unsupported credit audit event type");
            }
            if (event.eventId() == null || event.reference() == null || event.clientSubject() == null
                    || event.actorSubject() == null || event.amount() == null
                    || event.channel() == null || event.status() == null
                    || event.occurredAt() == null || event.durationMonths() < 1
                    || event.amount().signum() <= 0) {
                throw new IllegalArgumentException("Incomplete credit audit event");
            }
            boolean creationHasInvalidStatus = CreditTopics.CREATED_EVENT.equals(event.eventType())
                    && !"PENDING".equals(event.status());
            boolean decisionHasInvalidValues = CreditTopics.DECIDED_EVENT.equals(event.eventType())
                    && (!"ACCEPTED".equals(event.status()) && !"REJECTED".equals(event.status())
                    || event.decisionReason() == null || event.decisionReason().isBlank());
            if (creationHasInvalidStatus || decisionHasInvalidValues) {
                throw new IllegalArgumentException("Inconsistent credit audit event");
            }
            if (!auditRepository.existsByEventId(event.eventId())) {
                auditRepository.saveAndFlush(new CreditAuditEntry(event));
            }
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Could not deserialize credit audit event", exception);
        }
    }
}
