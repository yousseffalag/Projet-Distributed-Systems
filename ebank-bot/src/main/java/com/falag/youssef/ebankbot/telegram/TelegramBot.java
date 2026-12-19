package com.falag.youssef.ebankbot.telegram;

import com.falag.youssef.ebankbot.services.EbankAIAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Locale;

@Component
@ConditionalOnProperty(name = "telegram.bot.enabled", havingValue = "true")
public class TelegramBot extends TelegramLongPollingBot {
    private static final Logger log = LoggerFactory.getLogger(TelegramBot.class);
    private static final Pattern LINK_COMMAND = Pattern.compile("^/link\\s+([A-Za-z0-9_-]{43})$");
    private static final Pattern REFERENCE = Pattern.compile(
            "(?i)(?:reference|référence)[^0-9a-f]*([0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12})");

    private final String botUsername;
    private final EbankAIAgent aiAgent;
    private final TelegramCreditFlow creditFlow;

    public TelegramBot(
            @Value("${telegram.bot.token:}") String botToken,
            @Value("${telegram.bot.username:EbankFalagBot}") String botUsername,
            EbankAIAgent aiAgent,
            TelegramCreditFlow creditFlow) {
        super(botToken);
        this.botUsername = botUsername;
        this.aiAgent = aiAgent;
        this.creditFlow = creditFlow;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }
        if (!"private".equals(update.getMessage().getChat().getType())) {
            log.warn("Ignored Telegram message outside a private chat");
            return;
        }
        String messageText = update.getMessage().getText();
        long chatId = update.getMessage().getChatId();
        try {
            Matcher linkCommand = LINK_COMMAND.matcher(messageText.trim());
            if (linkCommand.matches()) {
                String response = aiAgent.linkTelegramAccount(linkCommand.group(1), chatId);
                sendText(chatId, response != null && response.contains("Telegram account linked successfully.")
                        ? "Votre compte Telegram est associé à E-Bank. Envoyez /credit pour commencer."
                        : "L’association n’a pas pu être confirmée. Vérifiez le code et réessayez.");
                return;
            }
            if (messageText.toLowerCase(Locale.ROOT).contains("/link")
                    || Pattern.compile("(?<![A-Za-z0-9_-])[A-Za-z0-9_-]{43}(?![A-Za-z0-9_-])").matcher(messageText).find()) {
                sendText(chatId, "Pour associer le compte, envoyez /link suivi du code fourni par E-Bank.");
                return;
            }

            TelegramCreditFlow.FlowResult result = creditFlow.handle(chatId, messageText);
            if (result.kind() == TelegramCreditFlow.Kind.REPLY) {
                sendText(chatId, result.message());
                return;
            }
            if (result.kind() == TelegramCreditFlow.Kind.SUBMIT) {
                String response;
                try {
                    response = aiAgent.submitTelegramCredit(chatId, result.amount(),
                            result.durationMonths(), result.idempotencyKey());
                } catch (RuntimeException failure) {
                    log.warn("Dépôt MCP non confirmé ({})", failure.getClass().getSimpleName());
                    response = null;
                }
                Matcher reference = response == null ? REFERENCE.matcher("") : REFERENCE.matcher(response);
                if (reference.find()) {
                    sendText(chatId, "Demande de crédit enregistrée. Référence : " + reference.group(1));
                    creditFlow.complete(chatId, result.idempotencyKey());
                } else {
                    sendText(chatId, "Dépôt non confirmé. Vérifiez vos demandes et l’association /link dans E-Bank. "
                            + "Répondez CONFIRMER pour réessayer le même dépôt ou ANNULER pour quitter.");
                }
                return;
            }

            sendText(chatId, aiAgent.telegramChat(messageText));
        } catch (TelegramApiException exception) {
            log.error("Échec de réponse Telegram ({})", exception.getClass().getSimpleName());
        } catch (RuntimeException exception) {
            log.error("Échec du traitement Telegram ({})", exception.getClass().getSimpleName());
            try {
                sendText(chatId, "Le service est momentanément indisponible. Réessayez plus tard.");
            } catch (TelegramApiException sendException) {
                log.error("Échec de l’envoi du message d’indisponibilité");
            }
        }
    }

    void sendText(long chatId, String text) throws TelegramApiException {
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(String.valueOf(chatId));
        sendMessage.setText(text == null || text.isBlank()
                ? "Je n’ai pas reçu de réponse exploitable. Réessayez plus tard." : text);
        execute(sendMessage);
    }
}
