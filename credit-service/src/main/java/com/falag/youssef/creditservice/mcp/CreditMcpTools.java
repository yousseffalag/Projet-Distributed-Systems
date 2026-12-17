package com.falag.youssef.creditservice.mcp;

import com.falag.youssef.creditservice.dto.CreditRequestResponse;
import com.falag.youssef.creditservice.entities.CreditRequest;
import com.falag.youssef.creditservice.model.CreditChannel;
import com.falag.youssef.creditservice.services.CreditRequestService;
import com.falag.youssef.creditservice.services.TelegramLinkService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class CreditMcpTools {
    private final TelegramLinkService telegramLinkService;
    private final CreditRequestService creditRequestService;

    public CreditMcpTools(TelegramLinkService telegramLinkService, CreditRequestService creditRequestService) {
        this.telegramLinkService = telegramLinkService;
        this.creditRequestService = creditRequestService;
    }

    @McpTool(name = "linkTelegramAccount",
            description = "Link the verified E-Bank account to this Telegram chat using a one-time code")
    public String linkTelegramAccount(
            @McpToolParam(description = "One-time code generated from the authenticated E-Bank session") String code,
            @McpToolParam(description = "Telegram chat ID supplied by the bot") long telegramChatId) {
        telegramLinkService.claim(code, telegramChatId);
        return "Telegram account linked successfully.";
    }

    @McpTool(name = "createTelegramCreditRequest",
            description = "Create a Telegram credit request after the client explicitly confirms the summary")
    public CreditRequestResponse createTelegramCreditRequest(
            @McpToolParam(description = "Telegram chat ID supplied by the bot") long telegramChatId,
            @McpToolParam(description = "Requested credit amount") BigDecimal amount,
            @McpToolParam(description = "Requested duration in months") int durationMonths,
            @McpToolParam(description = "Stable idempotency key for this confirmed conversation") String idempotencyKey) {
        String clientSubject = telegramLinkService.requireClientSubject(telegramChatId);
        CreditRequest request = creditRequestService.create(clientSubject, amount, durationMonths,
                CreditChannel.TELEGRAM, idempotencyKey);
        return CreditRequestResponse.from(request);
    }
}
