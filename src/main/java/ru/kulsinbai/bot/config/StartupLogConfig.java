package ru.kulsinbai.bot.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Выводит информативные логи при старте приложения: бот запущен, timezone, clientId, воронки,
 * готовность к приёму команд Telegram.
 */
@Component
@Order(1)
public class StartupLogConfig implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger("Startup");

    private final ReportAppProperties appProperties;

    public StartupLogConfig(ReportAppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("Бот запущен");
        log.info("Таймзона: {}", appProperties.getTimezone());
        log.info("Client ID: {}", appProperties.getClientId() != null ? appProperties.getClientId() : "(не задан)");
        log.info("Воронки: {}", appProperties.getPipelines());
        log.info("Бот готов принимать команды Telegram");
    }
}
