package ru.kulsinbai.bot.dto;

import java.math.BigDecimal;

/**
 * Метрики продаж и отказов по закрытым сделкам (closed_at).
 */
public record SalesMetricsDto(
    long wonCount,
    BigDecimal wonSum,
    long lostCount,
    BigDecimal lostSum,
    long lostBudgetUnknownCount
) {
    /** Сумма потенциально недополученного по отказам (может быть неизвестна). */
    public boolean hasKnownLostSum() {
        return lostSum != null && lostSum.signum() != 0;
    }
}
