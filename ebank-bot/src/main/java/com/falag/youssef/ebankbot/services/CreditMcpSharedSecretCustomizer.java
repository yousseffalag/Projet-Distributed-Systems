package com.falag.youssef.ebankbot.services;

import io.modelcontextprotocol.client.transport.customizer.McpSyncHttpClientRequestCustomizer;
import io.modelcontextprotocol.common.McpTransportContext;
import reactor.util.annotation.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpRequest;

@Component
public class CreditMcpSharedSecretCustomizer implements McpSyncHttpClientRequestCustomizer {
    private static final String SECRET_HEADER = "X-MCP-Shared-Secret";

    private final URI creditMcpUri;
    private final String sharedSecret;

    public CreditMcpSharedSecretCustomizer(
            @Value("${CREDIT_MCP_URL:http://localhost:8059}") String creditMcpUrl,
            @Value("${CREDIT_MCP_SHARED_SECRET:local-dev-change-me}") String sharedSecret) {
        this.creditMcpUri = URI.create(creditMcpUrl);
        this.sharedSecret = sharedSecret;
    }

    @Override
    public void customize(HttpRequest.Builder builder, String method, URI endpoint, @Nullable String body,
                          McpTransportContext context) {
        if (sameOrigin(endpoint, creditMcpUri)) {
            builder.header(SECRET_HEADER, sharedSecret);
        }
    }

    private static boolean sameOrigin(URI endpoint, URI configuredService) {
        return endpoint.getScheme() != null
                && endpoint.getHost() != null
                && endpoint.getScheme().equalsIgnoreCase(configuredService.getScheme())
                && endpoint.getHost().equalsIgnoreCase(configuredService.getHost())
                && effectivePort(endpoint) == effectivePort(configuredService);
    }

    private static int effectivePort(URI uri) {
        if (uri.getPort() >= 0) {
            return uri.getPort();
        }
        return "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
    }
}
