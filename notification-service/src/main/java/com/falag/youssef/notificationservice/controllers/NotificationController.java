package com.falag.youssef.notificationservice.controllers;

import com.falag.youssef.notificationservice.dto.NotificationResponse;
import com.falag.youssef.notificationservice.services.NotificationPersistenceService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationPersistenceService notificationService;

    public NotificationController(NotificationPersistenceService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    @PreAuthorize("hasRole('CLIENT')")
    public List<NotificationResponse> mine(JwtAuthenticationToken authentication) {
        return notificationService.findForClient(authentication.getToken().getSubject()).stream()
                .map(NotificationResponse::from)
                .toList();
    }
}
