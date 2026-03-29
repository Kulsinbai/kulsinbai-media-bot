package ru.kulsinbai.bot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import ru.kulsinbai.bot.telegram.KulsinbaiTelegramBot;

/**
 * Конфигурация Telegram бота.
 * Регистрирует бота при старте Spring Boot (Long Polling).
 */
@Configuration
public class TelegramConfig {

    @Bean
    public TelegramBotsApi telegramBotsApi(KulsinbaiTelegramBot bot) throws TelegramApiException {
        TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
        api.registerBot(bot);
        return api;
    }
}
