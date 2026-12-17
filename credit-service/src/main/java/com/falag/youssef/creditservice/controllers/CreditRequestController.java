package com.falag.youssef.creditservice.controllers;

import com.falag.youssef.creditservice.dto.*;
import com.falag.youssef.creditservice.entities.CreditRequest;
import com.falag.youssef.creditservice.model.CreditChannel;
import com.falag.youssef.creditservice.model.CreditStatus;
import com.falag.youssef.creditservice.services.CreditRequestService;
import com.falag.youssef.creditservice.services.TelegramLinkService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class CreditRequestController {
    private final CreditRequestService creditRequestService;
    private final TelegramLinkService telegramLinkService;

    public CreditRequestController(CreditRequestService creditRequestService,
                                   TelegramLinkService telegramLinkService) {
        this.creditRequestService = creditRequestService;
        this.telegramLinkService = telegramLinkService;
    }

    @PostMapping("/credit-requests")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<CreditRequestResponse> submit(
            @Valid @RequestBody CreateCreditRequest request,
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey,
            JwtAuthenticationToken authentication) {
        String key = idempotencyKey == null ? UUID.randomUUID().toString() : idempotencyKey;
        CreditRequest created = creditRequestService.create(authentication.getToken().getSubject(),
                request.amount(), request.durationMonths(), CreditChannel.ANGULAR, key);
        return ResponseEntity.created(URI.create("/api/credit-requests/" + created.getReference()))
                .body(CreditRequestResponse.from(created));
    }

    @GetMapping("/credit-requests/mine")
    @PreAuthorize("hasRole('CLIENT')")
    public List<CreditRequestResponse> mine(JwtAuthenticationToken authentication) {
        return creditRequestService.findMine(authentication.getToken().getSubject()).stream()
                .map(CreditRequestResponse::from)
                .toList();
    }

    @GetMapping("/credit-requests/{reference}")
    @PreAuthorize("hasAnyRole('CLIENT', 'ADVISOR')")
    public CreditRequestResponse getByReference(@PathVariable String reference, Authentication authentication) {
        CreditRequest request = creditRequestService.findByReference(reference);
        boolean advisor = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADVISOR"));
        if (!advisor && authentication instanceof JwtAuthenticationToken jwt
                && !request.getClientSubject().equals(jwt.getToken().getSubject())) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return CreditRequestResponse.from(request);
    }

    @GetMapping("/advisor/credit-requests")
    @PreAuthorize("hasRole('ADVISOR')")
    public List<CreditRequestResponse> forAdvisor(
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(required = false) CreditStatus status) {
        return creditRequestService.findForAdvisor(from, to, status).stream()
                .map(CreditRequestResponse::from)
                .toList();
    }

    @PutMapping("/advisor/credit-requests/{reference}/decision")
    @PreAuthorize("hasRole('ADVISOR')")
    public CreditRequestResponse decide(@PathVariable String reference,
                                        @Valid @RequestBody DecideCreditRequest decision,
                                        JwtAuthenticationToken authentication) {
        return CreditRequestResponse.from(
                creditRequestService.decide(reference, decision.decision(), decision.reason(),
                        authentication.getToken().getSubject()));
    }

    @GetMapping("/advisor/credit-requests/dashboard")
    @PreAuthorize("hasRole('ADVISOR')")
    public CreditDashboard dashboard(@RequestParam(required = false) Instant from,
                                     @RequestParam(required = false) Instant to) {
        return creditRequestService.dashboard(from, to);
    }

    @PostMapping("/telegram/link-token")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<TelegramLinkResponse> createTelegramLinkToken(JwtAuthenticationToken authentication) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(telegramLinkService.createLinkToken(authentication.getToken().getSubject()));
    }
}
