package com.falag.youssef.ebankbot.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Map;

@Service
public class EbankAIAgent {

    private final ChatClient chatClient;
    private final ChatClient telegramAssistant;
    private final ToolCallbackProvider toolCallbackProvider;
    private final ObjectMapper objectMapper;

    public EbankAIAgent(ChatModel chatModel, ObjectProvider<ToolCallbackProvider> toolCallbackProvider,
                        ObjectMapper objectMapper) {
        ChatClient.Builder builder = ChatClient.builder(chatModel)
                .defaultSystem("Vous êtes un assistant bancaire virtuel intelligent pour l'écosystème E-Bank développé par Falag Youssef. " +
                        "Vous avez accès aux microservices Customer Service et EBank Service via le protocole MCP (Model Context Protocol). " +
                        "Vous pouvez rechercher des clients, consulter les détails et soldes des comptes bancaires, ou assister à la création de comptes. " +
                        "Pour le crédit, orientez vers le formulaire Angular ou la commande Telegram /credit. " +
                        "Ne fabriquez jamais de référence et ne dites jamais qu'une opération a réussi si son outil a échoué. " +
                        "Répondez avec courtoisie, clarté et précision professionnelle.");

        this.toolCallbackProvider = toolCallbackProvider.getIfAvailable();
        this.objectMapper = objectMapper;
        if (this.toolCallbackProvider != null) {
            builder.defaultTools(publicChatTools(this.toolCallbackProvider));
        }
        this.chatClient = builder.build();
        // A private Telegram conversation alone does not authenticate a banking customer.
        this.telegramAssistant = ChatClient.builder(chatModel)
                .defaultSystem("Répondez aux questions générales sur E-Bank. Vous n’avez accès à aucun dossier. "
                        + "Ne demandez ni identifiant, ni mot de passe, ni code de liaison. "
                        + "Pour un crédit, indiquez /credit. Pour suivre une demande, indiquez l’espace client Angular.")
                .build();
    }

    public String telegramChat(String query) {
        return telegramAssistant.prompt().user(query).call().content();
    }

    public String chat(String query) {
        return this.chatClient.prompt()
                .user(query)
                .call()
                .content();
    }

    public String linkTelegramAccount(String code, long telegramChatId) {
        return callMcpTool("linkTelegramAccount", Map.of("code", code, "telegramChatId", telegramChatId));
    }

    public String submitTelegramCredit(long telegramChatId, BigDecimal amount,
                                       int durationMonths, String idempotencyKey) {
        return callMcpTool("createTelegramCreditRequest", Map.of(
                "telegramChatId", telegramChatId,
                "amount", amount,
                "durationMonths", durationMonths,
                "idempotencyKey", idempotencyKey));
    }

    private String callMcpTool(String expectedName, Map<String, Object> arguments) {
        if (toolCallbackProvider == null) {
            throw new IllegalStateException("Credit MCP tools are unavailable");
        }
        ToolCallback[] callbacks = toolCallbackProvider.getToolCallbacks();
        var matches = Arrays.stream(callbacks)
                .filter(callback -> {
                    String name = callback.getToolDefinition().name();
                    return name.endsWith(expectedName);
                })
                .toList();
        if (matches.size() != 1) {
            throw new IllegalStateException("Expected exactly one MCP tool named " + expectedName
                    + ", found " + matches.size());
        }
        try {
            return matches.get(0).call(objectMapper.writeValueAsString(arguments));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize MCP tool arguments", exception);
        }
    }

    static ToolCallbackProvider publicChatTools(ToolCallbackProvider provider) {
        ToolCallback[] callbacks = Arrays.stream(provider.getToolCallbacks())
                .filter(callback -> !isCreditSubmissionTool(callback))
                .toArray(ToolCallback[]::new);
        return ToolCallbackProvider.from(callbacks);
    }

    private static boolean isCreditSubmissionTool(ToolCallback callback) {
        String name = callback.getToolDefinition().name();
        return name.endsWith("linkTelegramAccount") || name.endsWith("createTelegramCreditRequest");
    }
}
