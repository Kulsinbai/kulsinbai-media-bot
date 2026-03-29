package ru.kulsinbai.bot.service;

import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import ru.kulsinbai.bot.model.ReportType;

import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Сервис обработки команд бота.
 * Разбирает команды и делегирует логику отчётов в {@link ReportService}.
 */
@Service
public class CommandService {

    private static final String COMMAND_START = "/start";
    private static final String COMMAND_HELP = "/help";
    private static final String MESSAGE_BOT_STARTED = "Бот запущен";

    private final ReportService reportService;

    public CommandService(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * Обрабатывает входящее обновление (сообщение/команду) и возвращает ответ для отправки,
     * либо null, если отправлять ничего не нужно.
     */
    public SendMessage processUpdate(Update update) {
        if (update == null || !update.hasMessage() || !update.getMessage().hasText()) {
            return null;
        }

        String text = update.getMessage().getText().trim();
        Long chatId = update.getMessage().getChatId();

        if (COMMAND_START.equalsIgnoreCase(text)) {
            return buildReply(chatId, MESSAGE_BOT_STARTED);
        }

        if (COMMAND_HELP.equalsIgnoreCase(text)) {
            return buildReply(chatId, buildHelpText());
        }

        var reportType = ReportType.fromCommand(text);
        if (reportType.isPresent()) {
            String reportText = reportService.getReport(reportType.get()).getContent();
            return buildReply(chatId, reportText);
        }

        return null;
    }

    private String buildHelpText() {
        String reportCommands = Stream.of(ReportType.values())
                .map(t -> t.getCommand() + " — " + t.getDescription())
                .collect(Collectors.joining("\n"));
        return "Доступные команды:\n\n"
                + "/start — Запуск бота\n"
                + reportCommands + "\n"
                + "/help — Список команд";
    }

    private SendMessage buildReply(Long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText(text);
        return message;
    }
}
