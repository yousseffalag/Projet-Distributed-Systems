package com.falag.youssef.creditservice.entities;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "telegram_account_links", uniqueConstraints = {
        @UniqueConstraint(name = "uk_telegram_chat_id", columnNames = "telegram_chat_id"),
        @UniqueConstraint(name = "uk_telegram_client_subject", columnNames = "client_subject")
})
public class TelegramAccountLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "telegram_chat_id", nullable = false)
    private long telegramChatId;

    @Column(name = "client_subject", nullable = false, length = 200)
    private String clientSubject;

    @Column(name = "linked_at", nullable = false)
    private Instant linkedAt;

    protected TelegramAccountLink() {
    }

    public TelegramAccountLink(long telegramChatId, String clientSubject, Instant linkedAt) {
        this.telegramChatId = telegramChatId;
        this.clientSubject = clientSubject;
        this.linkedAt = linkedAt;
    }

    public long getTelegramChatId() {
        return telegramChatId;
    }

    public String getClientSubject() {
        return clientSubject;
    }

    public Instant getLinkedAt() {
        return linkedAt;
    }
}
