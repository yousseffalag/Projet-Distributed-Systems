package com.falag.youssef.creditservice.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.falag.youssef.creditservice.entities.CreditRequest;
import com.falag.youssef.creditservice.model.CreditChannel;
import com.falag.youssef.creditservice.model.CreditStatus;
import com.falag.youssef.creditservice.repositories.CreditEventOutboxRepository;
import com.falag.youssef.creditservice.repositories.CreditRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CreditRequestServiceTest {
    private CreditRequestRepository requestRepository;
    private CreditEventOutboxRepository outboxRepository;
    private CreditRequestService service;

    @BeforeEach
    void setUp() {
        requestRepository = mock(CreditRequestRepository.class);
        outboxRepository = mock(CreditEventOutboxRepository.class);
        service = new CreditRequestService(requestRepository, outboxRepository,
                new ObjectMapper().findAndRegisterModules());
    }

    @Test
    void createsPendingRequestAndOutboxEvent() {
        when(requestRepository.findByClientSubjectAndIdempotencyKey("client-1", "key-1"))
                .thenReturn(Optional.empty());

        CreditRequest result = service.create("client-1", new BigDecimal("12500.50"), 36,
                CreditChannel.ANGULAR, "key-1");

        assertEquals(CreditStatus.PENDING, result.getStatus());
        assertEquals(CreditChannel.ANGULAR, result.getChannel());
        assertEquals("client-1", result.getClientSubject());
        verify(requestRepository).save(any(CreditRequest.class));
        verify(outboxRepository).save(argThat(event -> event.getTopic().equals("credit.created")
                && event.getEventKey().equals(result.getReference())));
    }

    @Test
    void repeatedIdempotencyKeyReturnsExistingRequestWithoutPublishingAgain() {
        CreditRequest existing = new CreditRequest("ref-1", "client-1", new BigDecimal("100"), 12,
                CreditChannel.TELEGRAM, "key-1", java.time.Instant.now());
        when(requestRepository.findByClientSubjectAndIdempotencyKey("client-1", "key-1"))
                .thenReturn(Optional.of(existing));

        CreditRequest result = service.create("client-1", new BigDecimal("999"), 24,
                CreditChannel.TELEGRAM, "key-1");

        assertSame(existing, result);
        verify(requestRepository, never()).save(any());
        verifyNoInteractions(outboxRepository);
    }

    @Test
    void rejectsInvalidAmountBeforePersistence() {
        assertThrows(IllegalArgumentException.class, () -> service.create(
                "client-1", BigDecimal.ZERO, 12, CreditChannel.ANGULAR, "key-1"));

        verifyNoInteractions(requestRepository, outboxRepository);
    }

    @Test
    void advisorDecisionIsRetainedAndPublishesDecisionEvent() {
        CreditRequest request = new CreditRequest("ref-1", "client-1", new BigDecimal("500"), 12,
                CreditChannel.TELEGRAM, "key-1", Instant.now());
        when(requestRepository.findByReferenceForUpdate("ref-1")).thenReturn(Optional.of(request));

        CreditRequest result = service.decide("ref-1", CreditStatus.REJECTED,
                "Income is insufficient", "advisor-1");

        assertEquals(CreditStatus.REJECTED, result.getStatus());
        assertEquals("Income is insufficient", result.getDecisionReason());
        assertEquals("advisor-1", result.getDecidedBy());
        assertNotNull(result.getDecidedAt());
        verify(outboxRepository).save(argThat(event -> event.getTopic().equals("credit.decided")
                && event.getEventKey().equals("ref-1")));
    }

    @Test
    void alreadyDecidedRequestCannotBeChanged() {
        CreditRequest request = new CreditRequest("ref-1", "client-1", new BigDecimal("500"), 12,
                CreditChannel.ANGULAR, "key-1", Instant.now());
        request.decide(CreditStatus.ACCEPTED, "Approved", "advisor-1", Instant.now());
        when(requestRepository.findByReferenceForUpdate("ref-1")).thenReturn(Optional.of(request));

        assertThrows(CreditDomainException.class,
                () -> service.decide("ref-1", CreditStatus.REJECTED, "Changed my mind", "advisor-2"));

        verifyNoInteractions(outboxRepository);
    }
}
