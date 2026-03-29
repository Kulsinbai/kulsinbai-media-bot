package ru.kulsinbai.bot.dto;

/**
 * Строка отчёта: источник обращений и количество.
 */
public record CommunicationSourceDto(String source, long count) {
}
