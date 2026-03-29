package ru.kulsinbai.bot.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.kulsinbai.bot.model.ReportPeriod;
import ru.kulsinbai.bot.model.ReportType;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit-тесты расчёта периодов отчётов.
 */
class ReportPeriodServiceTest {

    private ReportPeriodService reportPeriodService;
    private static final LocalDate REFERENCE_DATE = LocalDate.of(2026, 3, 6);

    @BeforeEach
    void setUp() {
        reportPeriodService = new ReportPeriodService();
    }

    @Test
    void getPeriod_yesterday() {
        ReportPeriod period = reportPeriodService.getPeriod(ReportType.YESTERDAY, REFERENCE_DATE);
        assertEquals(LocalDate.of(2026, 3, 6), period.startDate());
        assertEquals(LocalDate.of(2026, 3, 6), period.endDate());
    }

    @Test
    void getPeriod_week() {
        ReportPeriod period = reportPeriodService.getPeriod(ReportType.WEEK, REFERENCE_DATE);
        assertEquals(LocalDate.of(2026, 3, 2), period.startDate());
        assertEquals(LocalDate.of(2026, 3, 6), period.endDate());
    }

    @Test
    void getPeriod_prevWeek() {
        ReportPeriod period = reportPeriodService.getPeriod(ReportType.PREV_WEEK, REFERENCE_DATE);
        assertEquals(LocalDate.of(2026, 2, 23), period.startDate());
        assertEquals(LocalDate.of(2026, 3, 1), period.endDate());
    }

    @Test
    void getPeriod_month() {
        ReportPeriod period = reportPeriodService.getPeriod(ReportType.MONTH, REFERENCE_DATE);
        assertEquals(LocalDate.of(2026, 3, 1), period.startDate());
        assertEquals(LocalDate.of(2026, 3, 6), period.endDate());
    }

    @Test
    void getPeriod_prevMonth() {
        ReportPeriod period = reportPeriodService.getPeriod(ReportType.PREV_MONTH, REFERENCE_DATE);
        assertEquals(LocalDate.of(2026, 2, 1), period.startDate());
        assertEquals(LocalDate.of(2026, 2, 28), period.endDate());
    }
}
