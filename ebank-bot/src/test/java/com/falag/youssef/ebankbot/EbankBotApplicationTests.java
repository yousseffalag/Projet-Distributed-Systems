package com.falag.youssef.ebankbot;

import com.falag.youssef.ebankbot.services.EbankAIAgent;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {"spring.ai.mcp.client.enabled=false", "eureka.client.enabled=false",
        "telegram.bot.enabled=false", "GROQ_API_KEY=test-key", "GROQ_MODEL=groq-test"})
class EbankBotApplicationTests {
    private static HttpServer server;
    private static final AtomicReference<String> authorization = new AtomicReference<>();
    private static final AtomicReference<String> request = new AtomicReference<>();

    @DynamicPropertySource
    static void mockGroq(DynamicPropertyRegistry properties) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/openai/v1/chat/completions", exchange -> {
            try (exchange) {
                authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
                request.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                byte[] response = """
                        {"id":"test","object":"chat.completion","created":123,"model":"groq-test",
                         "choices":[{"index":0,"finish_reason":"stop","message":{"role":"assistant","content":"Bonjour"}}]}
                        """.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.length);
                exchange.getResponseBody().write(response);
            }
        });
        server.start();
        properties.add("spring.ai.openai.base-url", () -> "http://127.0.0.1:" + server.getAddress().getPort() + "/openai/v1");
    }

    @AfterAll
    static void stopServer() {
        if (server != null) server.stop(0);
    }

    @Test
    void chatUsesGroqConfiguration(@Autowired EbankAIAgent agent) {
        assertThat(agent.chat("Salut")).isEqualTo("Bonjour");
        assertThat(authorization.get()).isEqualTo("Bearer test-key");
        assertThat(request.get()).contains("groq-test", "Salut");
    }

}
