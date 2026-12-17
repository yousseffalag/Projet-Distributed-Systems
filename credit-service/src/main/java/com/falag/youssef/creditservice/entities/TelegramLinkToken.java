package com.falag.youssef.creditservice.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "telegram_link_tokens")
public class TelegramLinkToken {
    @Id
    @Column(name = "token_hash", length = 64)
    private String tokenHash;

    @Column(name = "client_subject", nullable = false, length = 200)
    private String clientSubject;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    protected TelegramLinkToken() {
    }

    public TelegramLinkToken(String tokenHash, String clientSubject, Instant expiresAt) {
        this.tokenHash = tokenHash;
        this.clientSubject = clientSubject;
        this.expiresAt = expiresAt;
    }

    public String getClientSubject() {
        return clientSubject;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }
}
