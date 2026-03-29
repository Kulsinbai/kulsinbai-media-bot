package ru.kulsinbai.bot.dto;

import java.util.List;

/**
 * Отчёт по одной воронке для форматирования текста.
 */
public record PipelineReportDto(
    String pipelineName,
    List<CommunicationSourceDto> communications,
    SalesMetricsDto salesMetrics,
    List<LossReasonDto> lossReasons
) {
}
