package com.falag.youssef.ebankbot.services;

import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.definition.ToolDefinition;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EbankAIAgentToolAccessTest {
    @Test
    void generalChatCannotInvokeTelegramLinkOrCreditSubmissionTools() {
        ToolCallback customerTool = tool("getAllCustomers");
        ToolCallback linkTool = tool("credit-service_linkTelegramAccount");
        ToolCallback creditTool = tool("credit-service_createTelegramCreditRequest");

        ToolCallbackProvider filtered = EbankAIAgent.publicChatTools(
                ToolCallbackProvider.from(customerTool, linkTool, creditTool));

        List<String> names = Arrays.stream(filtered.getToolCallbacks())
                .map(callback -> callback.getToolDefinition().name())
                .toList();
        assertEquals(List.of("getAllCustomers"), names);
    }

    private ToolCallback tool(String name) {
        ToolCallback callback = mock(ToolCallback.class);
        ToolDefinition definition = mock(ToolDefinition.class);
        when(definition.name()).thenReturn(name);
        when(callback.getToolDefinition()).thenReturn(definition);
        return callback;
    }
}
