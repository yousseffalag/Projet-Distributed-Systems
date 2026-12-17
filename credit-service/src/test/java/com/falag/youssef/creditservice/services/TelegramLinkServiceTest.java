package com.falag.youssef.creditservice.services;

import com.falag.youssef.creditservice.entities.TelegramLinkToken;
import com.falag.youssef.creditservice.repositories.TelegramAccountLinkRepository;
import com.falag.youssef.creditservice.repositories.TelegramLinkTokenRepository;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TelegramLinkServiceTest {
    @Test
    void oneTimeCodeLinksChatOnlyToItsVerifiedClientSubject() throws Exception {
        TelegramLinkTokenRepository tokenRepository = mock(TelegramLinkTokenRepository.class);
        TelegramAccountLinkRepository linkRepository = mock(TelegramAccountLinkRepository.class);
        TelegramLinkService service = new TelegramLinkService(tokenRepository, linkRepository);
        String code = "verified-link-code";
        TelegramLinkToken token = new TelegramLinkToken(hash(code), "keycloak-subject-1",
                Instant.now().plusSeconds(60));
        when(tokenRepository.findById(hash(code))).thenReturn(Optional.of(token));
        when(linkRepository.findByTelegramChatId(42L)).thenReturn(Optional.empty());
        when(linkRepository.findByClientSubject("keycloak-subject-1")).thenReturn(Optional.empty());

        service.claim(code, 42L);

        verify(linkRepository).save(argThat(link -> link.getTelegramChatId() == 42L
                && link.getClientSubject().equals("keycloak-subject-1")));
        verify(tokenRepository).delete(token);
    }

    @Test
    void unlinkedTelegramChatCannotResolveAClientIdentity() {
        TelegramLinkTokenRepository tokenRepository = mock(TelegramLinkTokenRepository.class);
        TelegramAccountLinkRepository linkRepository = mock(TelegramAccountLinkRepository.class);
        when(linkRepository.findByTelegramChatId(42L)).thenReturn(Optional.empty());
        TelegramLinkService service = new TelegramLinkService(tokenRepository, linkRepository);

        assertThrows(CreditDomainException.class, () -> service.requireClientSubject(42L));
    }

    private String hash(String value) throws Exception {
        return Base64.getEncoder().encodeToString(
                MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
    }
}
