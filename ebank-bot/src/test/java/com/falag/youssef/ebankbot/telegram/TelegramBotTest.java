package com.falag.youssef.ebankbot.telegram;

import com.falag.youssef.ebankbot.services.EbankAIAgent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TelegramBotTest {
    private final EbankAIAgent agent = mock(EbankAIAgent.class);
    private final List<String> replies = new ArrayList<>();
    private final TelegramBot bot = new TelegramBot("test", "test", agent, new TelegramCreditFlow()) {
        @Override void sendText(long id, String text) {
            replies.add(text);
        }
    };

    private void receive(long id, String type, String text) {
        Update update = mock(Update.class, RETURNS_DEEP_STUBS);
        when(update.hasMessage()).thenReturn(true);
        when(update.getMessage().hasText()).thenReturn(true);
        when(update.getMessage().getChat().getType()).thenReturn(type);
        when(update.getMessage().getChatId()).thenReturn(id);
        when(update.getMessage().getText()).thenReturn(text);
        bot.onUpdateReceived(update);
    }

    private void send(String... messages) {
        for (String text : messages) receive(42, "private", text);
    }

    @Test
    void linkOnlyUsesPrivateChatAndBypassesLanguageModel() {
        String code = "a".repeat(43);
        receive(-1, "group", "/link " + code);
        assertThat(replies).isEmpty();
        send("/start", code, "/link bad");
        verifyNoInteractions(agent);
        when(agent.linkTelegramAccount(code, 42)).thenReturn("Telegram account linked successfully.");
        send("/link " + code);
        verify(agent).linkTelegramAccount(code, 42);
        verifyNoMoreInteractions(agent);
        assertThat(replies.getLast()).contains("associé");
    }

    @Test
    void interruptionAndCrossChatConfirmationCannotCreateCredit() {
        send("/credit", "0", "1e9", "12,345", "1500", "-1", "12");
        assertThat(replies.getLast()).contains("1500 EUR", "12 mois", "CONFIRMER");
        receive(55, "private", "CONFIRMER");
        send("oui", "ANNULER", "CONFIRMER");
        verifyNoInteractions(agent);
    }

    @Test
    void onlyExplicitConfirmationSubmitsAndRetryReturnsTheServerReference() {
        String ref = "ec040be4-4808-4238-b5c5-153cbb6550ea";
        when(agent.submitTelegramCredit(eq(42L), eq(new BigDecimal("12500.50")), eq(36), anyString()))
                .thenThrow(new IllegalStateException())
                .thenReturn("[{\"type\":\"text\",\"text\":\"{\\\"reference\\\":\\\"" + ref + "\\\"}\"}]");
        send("/credit", "12500,50", "36", "oui");
        verifyNoInteractions(agent);
        send("CONFIRMER");
        assertThat(replies.getLast()).contains("non confirmé");
        send("CONFIRMER");
        assertThat(replies.getLast()).contains(ref);
        send("CONFIRMER");
        var keys = ArgumentCaptor.forClass(String.class);
        verify(agent, times(2)).submitTelegramCredit(eq(42L), eq(new BigDecimal("12500.50")), eq(36), keys.capture());
        assertThat(keys.getAllValues()).containsOnly(keys.getValue());
        verifyNoMoreInteractions(agent);
    }
}
