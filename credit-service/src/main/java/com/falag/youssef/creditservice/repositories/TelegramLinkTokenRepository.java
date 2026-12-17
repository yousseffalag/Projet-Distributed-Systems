package com.falag.youssef.creditservice.repositories;

import com.falag.youssef.creditservice.entities.TelegramLinkToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface TelegramLinkTokenRepository extends JpaRepository<TelegramLinkToken, String> {
    long deleteByExpiresAtBefore(Instant expiresAt);
}
