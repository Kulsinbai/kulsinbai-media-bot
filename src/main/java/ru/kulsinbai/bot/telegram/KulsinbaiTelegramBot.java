package ru.kulsinbai.bot.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.kulsinbai.bot.service.CommandService;

/**
 * Telegram-бот. Только принимает сообщения и передаёт обработку в {@link CommandService}.
 */
@Component
public class KulsinbaiTelegramBot extends TelegramLongPollingBot {

    private static final Logger logger = LoggerFactory.getLogger(KulsinbaiTelegramBot.class);

    private final CommandService commandService;

    @Value("${bot.token}")
    private String botToken;

    @Value("${bot.name}")
    private String botName;

    public KulsinbaiTelegramBot(CommandService commandService) {
        this.commandService = commandService;
    }

    @Override
    public String getBotUsername() {
        return botName;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update != null && update.hasMessage() && update.getMessage().hasText()) {
            Long chatId = update.getMessage().getChatId();
            String text = update.getMessage().getText();
            logger.info("Incoming message from chatId={}, text={}", chatId, text);
        }

        SendMessage reply = commandService.processUpdate(update);
        if (reply != null) {
            try {
                execute(reply);
            } catch (TelegramApiException e) {
                throw new RuntimeException("Ошибка отправки сообщения в Telegram", e);
            }
        }
    }
}
