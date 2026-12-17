package com.falag.youssef.creditservice.repositories;

import com.falag.youssef.creditservice.entities.TelegramAccountLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TelegramAccountLinkRepository extends JpaRepository<TelegramAccountLink, Long> {
    Optional<TelegramAccountLink> findByTelegramChatId(long telegramChatId);

    Optional<TelegramAccountLink> findByClientSubject(String clientSubject);
}
