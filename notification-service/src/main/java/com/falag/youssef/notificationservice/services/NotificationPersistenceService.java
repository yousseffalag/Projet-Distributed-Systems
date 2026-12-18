package com.falag.youssef.notificationservice.services;

import com.falag.youssef.creditevents.CreditEvent;
import com.falag.youssef.creditevents.CreditTopics;
import com.falag.youssef.notificationservice.entities.ClientNotification;
import com.falag.youssef.notificationservice.repositories.ClientNotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class NotificationPersistenceService {
    private final ClientNotificationRepository notificationRepository;

    public NotificationPersistenceService(ClientNotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public void recordDecision(CreditEvent event) {
        if (event == null || !CreditTopics.DECIDED_EVENT.equals(event.eventType())
                || event.eventId() == null || event.reference() == null || event.clientSubject() == null
                || event.actorSubject() == null || event.status() == null || event.occurredAt() == null
                || (!"ACCEPTED".equals(event.status()) && !"REJECTED".equals(event.status()))
                || event.decisionReason() == null || event.decisionReason().isBlank()) {
            throw new IllegalArgumentException("Invalid credit decision event");
        }
        if (notificationRepository.findByEventId(event.eventId()).isPresent()) {
            return;
        }
        String decision = "ACCEPTED".equals(event.status()) ? "acceptée" : "refusée";
        String message = "Votre demande de crédit " + event.reference() + " a été " + decision
                + ". Motif : " + event.decisionReason();
        notificationRepository.saveAndFlush(new ClientNotification(event.eventId(), event.reference(),
                event.clientSubject(), event.status(), message, Instant.now()));
    }

    @Transactional(readOnly = true)
    public List<ClientNotification> findForClient(String clientSubject) {
        return notificationRepository.findAllByClientSubjectOrderByCreatedAtDesc(clientSubject);
    }
}
