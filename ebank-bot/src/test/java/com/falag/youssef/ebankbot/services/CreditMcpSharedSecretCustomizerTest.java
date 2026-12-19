package com.falag.youssef.ebankbot.services;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpRequest;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class CreditMcpSharedSecretCustomizerTest {
    private final CreditMcpSharedSecretCustomizer customizer =
            new CreditMcpSharedSecretCustomizer("http://credit-service:8059", "test-secret");

    @Test
    void addsSharedSecretToCreditServiceRequests() {
        HttpRequest.Builder builder = mock(HttpRequest.Builder.class);

        customizer.customize(builder, "POST", URI.create("http://credit-service:8059/mcp"), null, null);

        verify(builder).header("X-MCP-Shared-Secret", "test-secret");
    }

    @Test
    void doesNotSendSharedSecretToOtherMcpServers() {
        HttpRequest.Builder builder = mock(HttpRequest.Builder.class);

        customizer.customize(builder, "POST", URI.create("http://customer-service:8056/mcp"), null, null);

        verify(builder, never()).header("X-MCP-Shared-Secret", "test-secret");
    }

    @Test
    void doesNotSendSharedSecretToAnotherPortOnTheSameHost() {
        HttpRequest.Builder builder = mock(HttpRequest.Builder.class);

        customizer.customize(builder, "POST", URI.create("http://credit-service:8060/mcp"), null, null);

        verify(builder, never()).header("X-MCP-Shared-Secret", "test-secret");
    }
}
