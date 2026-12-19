package com.falag.youssef.ebankbot.telegram;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.BotSession;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "telegram.bot.enabled", havingValue = "true")
class TelegramConfiguration {
    @Bean(destroyMethod = "stop")
    BotSession telegramSession(TelegramBot bot) throws TelegramApiException {
        if (!bot.getBotToken().matches("[0-9]+:[A-Za-z0-9_-]{30,}")) {
            throw new IllegalStateException("Configurez TELEGRAM_BOT_TOKEN avec le jeton fourni par BotFather.");
        }
        return new TelegramBotsApi(DefaultBotSession.class).registerBot(bot);
    }
}
