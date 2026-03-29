package ru.kulsinbai.bot.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Утилиты форматирования текста отчёта для Telegram.
 */
public final class ReportFormatUtils {

    private static final DateTimeFormatter DATE_FULL = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATE_SHORT = DateTimeFormatter.ofPattern("dd.MM");
    private static final Locale RU = Locale.forLanguageTag("ru");

    private ReportFormatUtils() {
    }

    /**
     * Дата в формате 06.03.2026.
     */
    public static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DATE_FULL);
    }

    /**
     * Дата в кратком формате 06.03 (для диапазона).
     */
    public static String formatDateShort(LocalDate date) {
        return date == null ? "" : date.format(DATE_SHORT);
    }

    /**
     * Диапазон дат: "06.03.2026" или "06.03 - 08.03" при разных датах.
     */
    public static String formatDateRange(LocalDate start, LocalDate end) {
        if (start == null) return "";
        if (end == null || start.equals(end)) return formatDate(start);
        return formatDateShort(start) + " - " + formatDateShort(end);
    }

    /**
     * Сумма с пробелами между тысячами, без копеек: 172 400 ₽.
     */
    public static String formatMoney(BigDecimal value) {
        if (value == null) return "0 ₽";
        long n = value.setScale(0, RoundingMode.HALF_UP).longValue();
        return formatLongWithSpaces(n) + " ₽";
    }

    /**
     * Целое число с пробелами между тысячами (для вставки в текст с отдельным "₽").
     */
    public static String formatMoneyValueOnly(BigDecimal value) {
        if (value == null) return "0";
        long n = value.setScale(0, RoundingMode.HALF_UP).longValue();
        return formatLongWithSpaces(n);
    }

    private static String formatLongWithSpaces(long n) {
        return String.format(RU, "%,d", n).replace('\u00A0', ' ');
    }

    /**
     * Склонение слова "сделка": 1 сделка, 2 сделки, 5 сделок, 21 сделка, 24 сделки, 27 сделок.
     */
    public static String pluralizeDeals(long count) {
        long mod10 = count % 10;
        long mod100 = count % 100;
        if (mod10 == 1 && mod100 != 11) return count + " сделка";
        if (mod10 >= 2 && mod10 <= 4 && (mod100 < 10 || mod100 >= 20)) return count + " сделки";
        return count + " сделок";
    }
}
