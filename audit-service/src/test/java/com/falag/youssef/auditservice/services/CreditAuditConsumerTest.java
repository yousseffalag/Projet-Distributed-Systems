package com.falag.youssef.auditservice.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.falag.youssef.auditservice.repositories.CreditAuditRepository;
import com.falag.youssef.creditevents.CreditEvent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.Mockito.*;

class CreditAuditConsumerTest {
    @Test
    void replayedEventDoesNotCreateAnotherAuditRecord() throws Exception {
        CreditAuditRepository repository = mock(CreditAuditRepository.class);
        when(repository.existsByEventId("event-1")).thenReturn(true);
        ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
        CreditAuditConsumer consumer = new CreditAuditConsumer(objectMapper, repository);
        CreditEvent event = new CreditEvent("event-1", "CREDIT_REQUEST_CREATED", "ref-1", "client-1", "client-1",
                new BigDecimal("100"), 12, "TELEGRAM", "PENDING", null, Instant.now());

        consumer.consume(objectMapper.writeValueAsString(event));

        verify(repository, never()).saveAndFlush(any());
    }
}
