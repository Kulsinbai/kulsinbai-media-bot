package ru.kulsinbai.bot.service;

import org.springframework.stereotype.Service;
import ru.kulsinbai.bot.model.ReportPeriod;
import ru.kulsinbai.bot.model.ReportType;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/**
 * Сервис расчёта периода дат для отчётов.
 * Использует только java.time; неделя — понедельник–воскресенье.
 * Отчёты считаются относительно «вчера», чтобы не включать неполный текущий день.
 */
@Service
public class ReportPeriodService {

    /**
     * Возвращает период для указанного типа отчёта относительно переданной даты.
     * Обычно передают {@link LocalDate#now()}{@code .minusDays(1)} (вчера), чтобы не включать сегодня.
     */
    public ReportPeriod getPeriod(ReportType type, LocalDate referenceDate) {
        return switch (type) {
            case YESTERDAY -> periodForYesterday(referenceDate);
            case WEEK -> periodForWeek(referenceDate);
            case PREV_WEEK -> periodForPrevWeek(referenceDate);
            case MONTH -> periodForMonth(referenceDate);
            case PREV_MONTH -> periodForPrevMonth(referenceDate);
        };
    }

    /**
     * Период для типа YESTERDAY: один день.
     * Вызывающий код передаёт referenceDate = now().minusDays(1), тогда startDate = endDate = вчера.
     */
    private static ReportPeriod periodForYesterday(LocalDate date) {
        return new ReportPeriod(date, date);
    }

    /**
     * Период для типа WEEK: понедельник недели referenceDate — referenceDate (без полного воскресенья).
     */
    private static ReportPeriod periodForWeek(LocalDate date) {
        LocalDate startDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return new ReportPeriod(startDate, date);
    }

    /**
     * Период для типа PREV_WEEK: понедельник–воскресенье предыдущей недели относительно referenceDate.
     */
    private static ReportPeriod periodForPrevWeek(LocalDate date) {
        LocalDate currentWeekStart = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate previousWeekStart = currentWeekStart.minusWeeks(1);
        LocalDate previousWeekEnd = previousWeekStart.plusDays(6);
        return new ReportPeriod(previousWeekStart, previousWeekEnd);
    }

    /**
     * Период для типа MONTH: первое число месяца referenceDate — referenceDate (без полного конца месяца).
     */
    private static ReportPeriod periodForMonth(LocalDate date) {
        LocalDate startDate = date.with(TemporalAdjusters.firstDayOfMonth());
        return new ReportPeriod(startDate, date);
    }

    /**
     * Период для типа PREV_MONTH: первый и последний день предыдущего месяца.
     */
    private static ReportPeriod periodForPrevMonth(LocalDate date) {
        LocalDate prevMonth = date.minusMonths(1);
        LocalDate first = prevMonth.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate last = prevMonth.with(TemporalAdjusters.lastDayOfMonth());
        return new ReportPeriod(first, last);
    }
}
