package ru.kulsinbai.bot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.kulsinbai.bot.config.ReportAppProperties;
import ru.kulsinbai.bot.model.ReportType;

@Service
public class ReportScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReportScheduler.class);

    private final ReportService reportService;
    private final TelegramSenderService telegramSenderService;
    private final ReportAppProperties reportAppProperties;

    public ReportScheduler(
            ReportService reportService,
            TelegramSenderService telegramSenderService,
            ReportAppProperties reportAppProperties
    ) {
        this.reportService = reportService;
        this.telegramSenderService = telegramSenderService;
        this.reportAppProperties = reportAppProperties;
    }

    @Scheduled(cron = "${app.report.daily-cron}", zone = "${app.timezone}")
    public void sendYesterdayReport() {
        Long chatId = reportAppProperties.getReportChatId();
        if (chatId == null) {
            log.warn("Ежедневный отчёт не отправлен: app.report-chat-id не задан");
            return;
        }

        try {
            log.info("Старт отправки ежедневного отчёта за вчера (chatId={})", chatId);
            String reportText = reportService.getReport(ReportType.YESTERDAY).getContent();
            telegramSenderService.sendMessage(chatId, reportText);
            log.info("Ежедневный отчёт успешно отправлен (chatId={})", chatId);
        } catch (Exception e) {
            log.error("Ошибка отправки ежедневного отчёта (chatId={})", chatId, e);
        }
    }
}
