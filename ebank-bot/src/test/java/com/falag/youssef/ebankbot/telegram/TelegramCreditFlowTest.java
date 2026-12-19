package com.falag.youssef.ebankbot.telegram;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TelegramCreditFlowTest {
    @Test
    void submitsOnlyAfterExplicitConfirmationAndRetainsStableRetryKey() {
        TelegramCreditFlow flow = new TelegramCreditFlow();

        assertEquals(TelegramCreditFlow.Kind.REPLY, flow.handle(42L, "/credit").kind());
        assertEquals(TelegramCreditFlow.Kind.REPLY, flow.handle(42L, "12500,50").kind());
        assertEquals(TelegramCreditFlow.Kind.REPLY, flow.handle(42L, "36").kind());

        TelegramCreditFlow.FlowResult firstConfirmation = flow.handle(42L, "CONFIRMER");
        TelegramCreditFlow.FlowResult retry = flow.handle(42L, "CONFIRMER");
        assertEquals(TelegramCreditFlow.Kind.SUBMIT, firstConfirmation.kind());
        assertEquals(firstConfirmation.idempotencyKey(), retry.idempotencyKey());
        assertEquals("12500.50", firstConfirmation.amount().toPlainString());
        assertEquals(36, firstConfirmation.durationMonths());
    }

    @Test
    void cancelClearsUnconfirmedDraft() {
        TelegramCreditFlow flow = new TelegramCreditFlow();
        flow.handle(42L, "/credit");
        flow.handle(42L, "1000");
        flow.handle(42L, "12");

        assertTrue(flow.handle(42L, "ANNULER").message().contains("Aucune demande"));
        assertEquals(TelegramCreditFlow.Kind.REPLY, flow.handle(42L, "CONFIRMER").kind());
    }

    @Test
    void staleConfirmationCannotSubmitAnInterruptedDraft() {
        var clock = org.mockito.Mockito.mock(java.time.Clock.class);
        var start = java.time.Instant.EPOCH;
        org.mockito.Mockito.when(clock.instant()).thenReturn(start, start, start, start.plusSeconds(900));
        var flow = new TelegramCreditFlow(clock);
        flow.handle(42, "/credit");
        flow.handle(42, "1200");
        flow.handle(42, "12");
        assertTrue(flow.handle(42, "CONFIRMER").message().contains("expirée"));
        assertEquals(TelegramCreditFlow.Kind.REPLY, flow.handle(42, "CONFIRMER").kind());
    }
}
