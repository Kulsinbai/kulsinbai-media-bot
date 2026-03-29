package ru.kulsinbai.bot.service;

import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.kulsinbai.bot.telegram.KulsinbaiTelegramBot;

@Service
public class TelegramSenderService {

    private final KulsinbaiTelegramBot telegramBot;

    public TelegramSenderService(KulsinbaiTelegramBot telegramBot) {
        this.telegramBot = telegramBot;
    }

    public void sendMessage(Long chatId, String text) {
        if (chatId == null) {
            throw new IllegalArgumentException("chatId is null");
        }
        if (text == null || text.isBlank()) {
            return;
        }

        SendMessage message = new SendMessage(chatId.toString(), text);
        try {
            telegramBot.execute(message);
        } catch (TelegramApiException e) {
            throw new RuntimeException("Ошибка отправки сообщения в Telegram", e);
        }
    }
}
