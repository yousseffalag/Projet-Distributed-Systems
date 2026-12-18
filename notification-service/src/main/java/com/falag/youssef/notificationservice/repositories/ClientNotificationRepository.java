package com.falag.youssef.notificationservice.repositories;

import com.falag.youssef.notificationservice.entities.ClientNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClientNotificationRepository extends JpaRepository<ClientNotification, Long> {
    Optional<ClientNotification> findByEventId(String eventId);

    List<ClientNotification> findAllByClientSubjectOrderByCreatedAtDesc(String clientSubject);
}
