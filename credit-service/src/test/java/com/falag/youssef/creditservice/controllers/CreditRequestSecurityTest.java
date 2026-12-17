package com.falag.youssef.creditservice.controllers;

import com.falag.youssef.creditservice.config.SecurityConfiguration;
import com.falag.youssef.creditservice.entities.CreditRequest;
import com.falag.youssef.creditservice.model.CreditChannel;
import com.falag.youssef.creditservice.services.CreditRequestService;
import com.falag.youssef.creditservice.services.TelegramLinkService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CreditRequestController.class)
@Import(SecurityConfiguration.class)
@TestPropertySource(properties = {
        "credit.mcp.shared-secret=test-secret",
        "spring.security.oauth2.resourceserver.jwt.issuer-uri=https://idp.example/realms/ebank"
})
class CreditRequestSecurityTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreditRequestService creditRequestService;

    @MockitoBean
    private TelegramLinkService telegramLinkService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void clientCannotAccessAdvisorDashboard() throws Exception {
        mockMvc.perform(get("/api/advisor/credit-requests/dashboard")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CLIENT")))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void clientCannotReadAnotherClientsRequestByReference() throws Exception {
        CreditRequest otherClientsRequest = new CreditRequest("reference-1", "client-2",
                new BigDecimal("1000"), 12, CreditChannel.ANGULAR, "key", Instant.now());
        when(creditRequestService.findByReference("reference-1")).thenReturn(otherClientsRequest);

        mockMvc.perform(get("/api/credit-requests/reference-1")
                        .with(jwt().jwt(token -> token.subject("client-1"))
                                .authorities(new SimpleGrantedAuthority("ROLE_CLIENT")))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void clientCanReadOnlyTheOwnRequestList() throws Exception {
        when(creditRequestService.findMine("client-1")).thenReturn(List.of());

        mockMvc.perform(get("/api/credit-requests/mine")
                        .with(jwt().jwt(token -> token.subject("client-1"))
                                .authorities(new SimpleGrantedAuthority("ROLE_CLIENT")))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
