package com.falag.youssef.notificationservice.services;

import com.falag.youssef.creditevents.CreditEvent;
import com.falag.youssef.notificationservice.repositories.ClientNotificationRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class NotificationPersistenceServiceTest {
    @Test
    void ignoresAnAlreadyProcessedDecisionEvent() {
        ClientNotificationRepository repository = mock(ClientNotificationRepository.class);
        when(repository.findByEventId("event-1")).thenReturn(Optional.of(mock(
                com.falag.youssef.notificationservice.entities.ClientNotification.class)));
        NotificationPersistenceService service = new NotificationPersistenceService(repository);
        CreditEvent event = new CreditEvent("event-1", "CREDIT_REQUEST_DECIDED", "ref-1", "client-1", "advisor-1",
                new BigDecimal("100"), 12, "ANGULAR", "ACCEPTED", "Approved", Instant.now());

        service.recordDecision(event);

        verify(repository, never()).saveAndFlush(any());
    }
}
