package ru.kulsinbai.bot.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit-тесты форматирования отчётов.
 */
class ReportFormatUtilsTest {

    @Test
    void formatMoney_172400() {
        assertEquals("172 400 ₽", ReportFormatUtils.formatMoney(new BigDecimal("172400")));
    }

    @Test
    void formatMoney_1200() {
        assertEquals("1 200 ₽", ReportFormatUtils.formatMoney(new BigDecimal("1200")));
    }

    @Test
    void formatMoney_zero() {
        assertEquals("0 ₽", ReportFormatUtils.formatMoney(BigDecimal.ZERO));
    }

    @Test
    void formatMoney_null() {
        assertEquals("0 ₽", ReportFormatUtils.formatMoney(null));
    }

    @Test
    void pluralizeDeals_1() {
        assertEquals("1 сделка", ReportFormatUtils.pluralizeDeals(1));
    }

    @Test
    void pluralizeDeals_2() {
        assertEquals("2 сделки", ReportFormatUtils.pluralizeDeals(2));
    }

    @Test
    void pluralizeDeals_5() {
        assertEquals("5 сделок", ReportFormatUtils.pluralizeDeals(5));
    }

    @Test
    void pluralizeDeals_21() {
        assertEquals("21 сделка", ReportFormatUtils.pluralizeDeals(21));
    }

    @Test
    void pluralizeDeals_24() {
        assertEquals("24 сделки", ReportFormatUtils.pluralizeDeals(24));
    }

    @Test
    void pluralizeDeals_27() {
        assertEquals("27 сделок", ReportFormatUtils.pluralizeDeals(27));
    }

    @Test
    void formatDate() {
        LocalDate date = LocalDate.of(2026, 3, 6);
        assertEquals("06.03.2026", ReportFormatUtils.formatDate(date));
    }

    @Test
    void formatDateRange_sameDay() {
        LocalDate start = LocalDate.of(2026, 3, 6);
        LocalDate end = LocalDate.of(2026, 3, 6);
        assertEquals("06.03.2026", ReportFormatUtils.formatDateRange(start, end));
    }

    @Test
    void formatDateRange_range() {
        LocalDate start = LocalDate.of(2026, 3, 3);
        LocalDate end = LocalDate.of(2026, 3, 6);
        assertEquals("03.03 - 06.03", ReportFormatUtils.formatDateRange(start, end));
    }
}
