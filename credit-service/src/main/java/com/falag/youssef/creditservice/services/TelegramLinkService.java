package com.falag.youssef.creditservice.services;

import com.falag.youssef.creditservice.entities.TelegramAccountLink;
import com.falag.youssef.creditservice.entities.TelegramLinkToken;
import com.falag.youssef.creditservice.dto.TelegramLinkResponse;
import com.falag.youssef.creditservice.repositories.TelegramAccountLinkRepository;
import com.falag.youssef.creditservice.repositories.TelegramLinkTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

@Service
public class TelegramLinkService {
    private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(10);
    private final SecureRandom secureRandom = new SecureRandom();
    private final TelegramLinkTokenRepository tokenRepository;
    private final TelegramAccountLinkRepository linkRepository;

    public TelegramLinkService(TelegramLinkTokenRepository tokenRepository,
                               TelegramAccountLinkRepository linkRepository) {
        this.tokenRepository = tokenRepository;
        this.linkRepository = linkRepository;
    }

    @Transactional
    public TelegramLinkResponse createLinkToken(String clientSubject) {
        tokenRepository.deleteByExpiresAtBefore(Instant.now());
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String code = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant expiresAt = Instant.now().plus(TOKEN_LIFETIME);
        tokenRepository.save(new TelegramLinkToken(hash(code), clientSubject, expiresAt));
        return new TelegramLinkResponse(code, expiresAt);
    }

    @Transactional
    public void claim(String code, long telegramChatId) {
        if (code == null || code.isBlank() || telegramChatId <= 0) {
            throw new IllegalArgumentException("A valid linking code and Telegram chat ID are required");
        }
        String tokenHash = hash(code);
        TelegramLinkToken token = tokenRepository.findById(tokenHash)
                .orElseThrow(() -> new CreditDomainException("The Telegram linking code is invalid or expired"));
        if (!token.getExpiresAt().isAfter(Instant.now())) {
            throw new CreditDomainException("The Telegram linking code is invalid or expired");
        }
        String clientSubject = token.getClientSubject();
        linkRepository.findByTelegramChatId(telegramChatId).ifPresent(existing -> {
            if (!existing.getClientSubject().equals(clientSubject)) {
                throw new CreditDomainException("This Telegram account is already linked to another client");
            }
        });
        linkRepository.findByClientSubject(clientSubject).ifPresent(existing -> {
            if (existing.getTelegramChatId() != telegramChatId) {
                throw new CreditDomainException("This E-Bank account is already linked to another Telegram account");
            }
        });
        if (linkRepository.findByTelegramChatId(telegramChatId).isEmpty()) {
            linkRepository.save(new TelegramAccountLink(telegramChatId, clientSubject, Instant.now()));
        }
        tokenRepository.delete(token);
    }

    @Transactional(readOnly = true)
    public String requireClientSubject(long telegramChatId) {
        return linkRepository.findByTelegramChatId(telegramChatId)
                .map(TelegramAccountLink::getClientSubject)
                .orElseThrow(() -> new CreditDomainException("Link your Telegram account from E-Bank before applying"));
    }

    private String hash(String value) {
        try {
            return Base64.getEncoder().encodeToString(
                    MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}
