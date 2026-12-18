package com.falag.youssef.notificationservice.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.falag.youssef.creditevents.CreditEvent;
import com.falag.youssef.creditevents.CreditTopics;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CreditDecisionConsumer {
    private final ObjectMapper objectMapper;
    private final NotificationPersistenceService notificationService;

    public CreditDecisionConsumer(ObjectMapper objectMapper, NotificationPersistenceService notificationService) {
        this.objectMapper = objectMapper;
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = CreditTopics.DECIDED, groupId = "${spring.kafka.consumer.group-id}")
    public void consume(String payload) {
        try {
            notificationService.recordDecision(objectMapper.readValue(payload, CreditEvent.class));
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Could not deserialize credit decision event", exception);
        }
    }
}
