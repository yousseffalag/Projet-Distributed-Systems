package com.falag.youssef.notificationservice.dto;

import com.falag.youssef.notificationservice.entities.ClientNotification;

import java.time.Instant;

public record NotificationResponse(
        String reference,
        String decision,
        String message,
        Instant createdAt) {
    public static NotificationResponse from(ClientNotification notification) {
        return new NotificationResponse(notification.getReference(), notification.getDecision(),
                notification.getMessage(), notification.getCreatedAt());
    }
}
