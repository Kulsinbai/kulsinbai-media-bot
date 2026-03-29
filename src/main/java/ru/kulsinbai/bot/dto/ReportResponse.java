package ru.kulsinbai.bot.dto;

/**
 * Ответ с отчётом. Сейчас — только текст; позже можно добавить метрики для ClickHouse.
 */
public class ReportResponse {

    private final String content;

    public ReportResponse(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }
}
