package com.falag.youssef.creditservice.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.falag.youssef.creditevents.CreditEvent;
import com.falag.youssef.creditevents.CreditTopics;
import com.falag.youssef.creditservice.dto.CreditDashboard;
import com.falag.youssef.creditservice.entities.CreditEventOutbox;
import com.falag.youssef.creditservice.entities.CreditRequest;
import com.falag.youssef.creditservice.model.CreditChannel;
import com.falag.youssef.creditservice.model.CreditStatus;
import com.falag.youssef.creditservice.repositories.CreditEventOutboxRepository;
import com.falag.youssef.creditservice.repositories.CreditRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CreditRequestService {
    private final CreditRequestRepository requestRepository;
    private final CreditEventOutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public CreditRequestService(CreditRequestRepository requestRepository,
                                CreditEventOutboxRepository outboxRepository,
                                ObjectMapper objectMapper) {
        this.requestRepository = requestRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public CreditRequest create(String clientSubject, BigDecimal amount, int durationMonths,
                                CreditChannel channel, String idempotencyKey) {
        if (clientSubject == null || clientSubject.isBlank()) {
            throw new IllegalArgumentException("A verified client identity is required");
        }
        if (amount == null || amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2
                || amount.compareTo(new BigDecimal("999999999999.99")) > 0
                || durationMonths < 1 || channel == null) {
            throw new IllegalArgumentException("Amount must be positive with at most two decimals; "
                    + "duration must be a positive number of months");
        }
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 100) {
            throw new IllegalArgumentException("A valid idempotency key is required");
        }
        var existing = requestRepository.findByClientSubjectAndIdempotencyKey(clientSubject, idempotencyKey);
        if (existing.isPresent()) {
            return existing.get();
        }

        Instant now = Instant.now();
        CreditRequest request = new CreditRequest(UUID.randomUUID().toString(), clientSubject, amount,
                durationMonths, channel, idempotencyKey, now);
        requestRepository.save(request);
        enqueueEvent(new CreditEvent(UUID.randomUUID().toString(), CreditTopics.CREATED_EVENT, request.getReference(),
                clientSubject, clientSubject, amount, durationMonths, channel.name(), CreditStatus.PENDING.name(),
                null, now),
                CreditTopics.CREATED);
        return request;
    }

    @Transactional
    public CreditRequest decide(String reference, CreditStatus decision, String reason, String advisorSubject) {
        if (decision != CreditStatus.ACCEPTED && decision != CreditStatus.REJECTED) {
            throw new IllegalArgumentException("A decision must be ACCEPTED or REJECTED");
        }
        if (reason == null || reason.isBlank() || advisorSubject == null || advisorSubject.isBlank()) {
            throw new IllegalArgumentException("A decision reason and verified advisor identity are required");
        }
        CreditRequest request = requestRepository.findByReferenceForUpdate(reference)
                .orElseThrow(() -> new CreditNotFoundException("Credit request not found"));
        if (request.getStatus() != CreditStatus.PENDING) {
            throw new CreditDomainException("This credit request has already been decided");
        }
        Instant now = Instant.now();
        request.decide(decision, reason.trim(), advisorSubject, now);
        requestRepository.save(request);
        enqueueEvent(new CreditEvent(UUID.randomUUID().toString(), CreditTopics.DECIDED_EVENT,
                request.getReference(), request.getClientSubject(), advisorSubject, request.getAmount(),
                request.getDurationMonths(), request.getChannel().name(), decision.name(),
                request.getDecisionReason(), now), CreditTopics.DECIDED);
        return request;
    }

    @Transactional(readOnly = true)
    public List<CreditRequest> findMine(String clientSubject) {
        return requestRepository.findAllByClientSubjectOrderByCreatedAtDesc(clientSubject);
    }

    @Transactional(readOnly = true)
    public CreditRequest findByReference(String reference) {
        return requestRepository.findByReference(reference)
                .orElseThrow(() -> new CreditNotFoundException("Credit request not found"));
    }

    @Transactional(readOnly = true)
    public List<CreditRequest> findForAdvisor(Instant from, Instant to, CreditStatus status) {
        validatePeriod(from, to);
        return requestRepository.findAll().stream()
                .filter(request -> from == null || !request.getCreatedAt().isBefore(from))
                .filter(request -> to == null || !request.getCreatedAt().isAfter(to))
                .filter(request -> status == null || request.getStatus() == status)
                .sorted((left, right) -> right.getCreatedAt().compareTo(left.getCreatedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public CreditDashboard dashboard(Instant from, Instant to) {
        validatePeriod(from, to);
        List<CreditRequest> requests = requestRepository.findAll().stream()
                .filter(request -> from == null || !request.getCreatedAt().isBefore(from))
                .filter(request -> to == null || !request.getCreatedAt().isAfter(to))
                .toList();
        long pending = requests.stream().filter(request -> request.getStatus() == CreditStatus.PENDING).count();
        long accepted = requests.stream().filter(request -> request.getStatus() == CreditStatus.ACCEPTED).count();
        long rejected = requests.stream().filter(request -> request.getStatus() == CreditStatus.REJECTED).count();
        List<CreditRequest> decided = requests.stream().filter(request -> request.getDecidedAt() != null).toList();
        double averageSeconds = decided.isEmpty() ? 0 : decided.stream()
                .mapToLong(request -> Duration.between(request.getCreatedAt(), request.getDecidedAt()).toMillis())
                .average().orElse(0) / 1000.0;
        return new CreditDashboard(pending, accepted, rejected, averageSeconds);
    }

    private void enqueueEvent(CreditEvent event, String topic) {
        try {
            outboxRepository.save(new CreditEventOutbox(event.eventId(), topic, event.reference(),
                    objectMapper.writeValueAsString(event), Instant.now()));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize credit event", exception);
        }
    }

    private void validatePeriod(Instant from, Instant to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("'from' must be before or equal to 'to'");
        }
    }
}
