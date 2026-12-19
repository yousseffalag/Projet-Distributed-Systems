package com.falag.youssef.ebankbot.telegram;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.UUID;

@Component
public class TelegramCreditFlow {
    private static final Duration TIMEOUT = Duration.ofMinutes(15);
    private final Clock clock;
    public TelegramCreditFlow() {
        this(Clock.systemUTC());
    }

    TelegramCreditFlow(Clock clock) {
        this.clock = clock;
    }

    private final ConcurrentMap<Long, Conversation> conversations = new ConcurrentHashMap<>();

    public synchronized FlowResult handle(long chatId, String text) {
        String answer = text.trim();
        Instant now = clock.instant();
        Conversation conversation = conversations.get(chatId);
        if (conversation != null && !now.isBefore(conversation.expiresAt)) {
            conversations.remove(chatId);
            if (!answer.equalsIgnoreCase("/credit")) {
                return FlowResult.reply("Session expirée. Vérifiez vos demandes dans E-Bank avant de relancer /credit.");
            }
            conversation = null;
        }
        if (answer.equalsIgnoreCase("/start") || answer.equalsIgnoreCase("/help")) {
            return FlowResult.reply("Bienvenue sur E-Bank ! Dans votre espace client, ouvrez Telegram et générez un code. "
                    + "Envoyez /link suivi du code ici, puis /credit pour une demande. "
                    + "ANNULER abandonne le brouillon avant confirmation. Utilisez uniquement ce chat privé.");
        }
        boolean confirmation = answer.equalsIgnoreCase("CONFIRMER") || answer.equalsIgnoreCase("/confirm");
        boolean cancellation = answer.equalsIgnoreCase("ANNULER") || answer.equalsIgnoreCase("/cancel");
        if (conversation == null) {
            if ("/credit".equalsIgnoreCase(answer)) {
                conversations.values().removeIf(draft -> !now.isBefore(draft.expiresAt));
                conversations.put(chatId, new Conversation(now.plus(TIMEOUT)));
                return FlowResult.reply("Quel montant souhaitez-vous emprunter en EUR ? Exemple : 12500,50. "
                        + "Le brouillon expire dans 15 minutes. Tapez ANNULER pour quitter.");
            }
            if (confirmation || cancellation) {
                return FlowResult.reply("Aucune demande en cours. Consultez votre espace client ou lancez /credit.");
            }
            return FlowResult.notHandled();
        }

        if (cancellation) {
            conversations.remove(chatId);
            if (conversation.attempted) {
                return FlowResult.reply("Suivi interrompu. Un dépôt déjà transmis ne peut pas être annulé ici. "
                        + "Vérifiez son statut dans votre espace E-Bank.");
            }
            return FlowResult.reply("Demande annulée. Aucune demande n’a été enregistrée.");
        }
        if (conversation.amount == null) {
            if (answer.matches("[0-9]{1,12}([.,][0-9]{1,2})?")) {
                BigDecimal amount = new BigDecimal(answer.replace(',', '.'));
                if (amount.signum() <= 0) {
                    return FlowResult.reply("Saisissez un montant positif avec au plus deux décimales.");
                }
                conversation.amount = amount;
                return FlowResult.reply("Sur combien de mois souhaitez-vous le crédit ?");
            }
            return FlowResult.reply("Montant invalide. Saisissez un nombre positif, par exemple 15000 ou 15000,50.");
        }
        if (conversation.durationMonths == null) {
            try {
                int duration = Integer.parseInt(answer);
                if (duration < 1) {
                    return FlowResult.reply("La durée doit être un nombre positif de mois.");
                }
                conversation.durationMonths = duration;
                return FlowResult.reply("Récapitulatif : " + conversation.amount.toPlainString()
                        + " EUR sur " + duration + " mois. Répondez CONFIRMER pour déposer ou ANNULER.");
            } catch (NumberFormatException exception) {
                return FlowResult.reply("Durée invalide. Saisissez un nombre positif de mois.");
            }
        }
        if (confirmation) {
            conversation.attempted = true;
            return FlowResult.submit(conversation.amount, conversation.durationMonths, conversation.idempotencyKey);
        }
        return FlowResult.reply("Répondez CONFIRMER pour déposer la demande ou ANNULER.");
    }

    public void complete(long chatId, String idempotencyKey) {
        conversations.computeIfPresent(chatId, (ignored, conversation) ->
                conversation.idempotencyKey.equals(idempotencyKey) ? null : conversation);
    }

    public record FlowResult(Kind kind, String message, BigDecimal amount, Integer durationMonths,
                             String idempotencyKey) {
        static FlowResult notHandled() {
            return new FlowResult(Kind.NOT_HANDLED, null, null, null, null);
        }

        static FlowResult reply(String message) {
            return new FlowResult(Kind.REPLY, message, null, null, null);
        }

        static FlowResult submit(BigDecimal amount, int durationMonths, String idempotencyKey) {
            return new FlowResult(Kind.SUBMIT, null, amount, durationMonths, idempotencyKey);
        }
    }

    public enum Kind {
        NOT_HANDLED,
        REPLY,
        SUBMIT
    }

    private static final class Conversation {
        private final Instant expiresAt;
        private boolean attempted;
        Conversation(Instant expiresAt) {
            this.expiresAt = expiresAt;
        }
        private final String idempotencyKey = UUID.randomUUID().toString();
        private BigDecimal amount;
        private Integer durationMonths;
    }
}
