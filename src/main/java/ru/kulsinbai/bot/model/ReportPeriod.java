package ru.kulsinbai.bot.model;

import java.time.LocalDate;

/**
 * Период отчёта: интервал дат от startDate до endDate (включительно).
 */
public record ReportPeriod(LocalDate startDate, LocalDate endDate) {

    /**
     * Проверяет корректность периода: startDate не позже endDate.
     */
    public ReportPeriod {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must be before or equal to endDate");
        }
    }
}
