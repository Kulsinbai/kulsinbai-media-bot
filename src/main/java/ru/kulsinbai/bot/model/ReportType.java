package ru.kulsinbai.bot.model;

import java.util.Arrays;
import java.util.Optional;

/**
 * Тип отчёта. Используется для выбора периода и в будущем — для запросов в ClickHouse.
 */
public enum ReportType {

    YESTERDAY("/today", "Отчёт за вчера", "вчера"),
    WEEK("/week", "Отчёт за текущую неделю (пн–вс)", "неделю"),
    PREV_WEEK("/prevweek", "Отчёт за предыдущую неделю", "предыдущую неделю"),
    MONTH("/month", "Отчёт за текущий месяц", "текущий месяц"),
    PREV_MONTH("/prevmonth", "Отчёт за предыдущий месяц", "предыдущий месяц");

    private final String command;
    private final String description;
    private final String reportLabel;

    ReportType(String command, String description, String reportLabel) {
        this.command = command;
        this.description = description;
        this.reportLabel = reportLabel;
    }

    public String getCommand() {
        return command;
    }

    public String getDescription() {
        return description;
    }

    /** Короткая подпись для текста отчёта (например: "Отчет за неделю: 2026-03-02 - 2026-03-08"). */
    public String getReportLabel() {
        return reportLabel;
    }

    /**
     * Определяет тип отчёта по тексту команды.
     */
    public static Optional<ReportType> fromCommand(String text) {
        if (text == null) {
            return Optional.empty();
        }
        String normalized = text.trim().toLowerCase();
        return Arrays.stream(values())
                .filter(t -> t.command.equalsIgnoreCase(normalized))
                .findFirst();
    }
}
