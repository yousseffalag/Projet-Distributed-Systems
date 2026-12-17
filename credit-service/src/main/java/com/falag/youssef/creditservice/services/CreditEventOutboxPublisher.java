package com.falag.youssef.creditservice.services;

import com.falag.youssef.creditservice.entities.CreditEventOutbox;
import com.falag.youssef.creditservice.repositories.CreditEventOutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class CreditEventOutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(CreditEventOutboxPublisher.class);
    private final CreditEventOutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public CreditEventOutboxPublisher(CreditEventOutboxRepository outboxRepository,
                                      KafkaTemplate<String, String> kafkaTemplate) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelayString = "${credit.outbox.poll-interval-ms:1000}")
    @Transactional
    public void publishPendingEvents() {
        for (CreditEventOutbox entry : outboxRepository.findTop100ByDeliveredAtIsNullOrderByCreatedAtAsc()) {
            try {
                kafkaTemplate.send(entry.getTopic(), entry.getEventKey(), entry.getPayload())
                        .get(10, TimeUnit.SECONDS);
                entry.markDelivered(Instant.now());
                outboxRepository.save(entry);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                log.error("Interrupted while publishing credit event {}", entry.getEventId(), exception);
                return;
            } catch (ExecutionException | TimeoutException exception) {
                log.error("Could not publish credit event {}; it will be retried", entry.getEventId(), exception);
                return;
            }
        }
    }
}
