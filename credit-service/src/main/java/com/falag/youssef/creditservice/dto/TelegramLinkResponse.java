package com.falag.youssef.creditservice.dto;

import java.time.Instant;

public record TelegramLinkResponse(String code, Instant expiresAt) {
}
