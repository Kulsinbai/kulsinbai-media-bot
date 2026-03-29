package ru.kulsinbai.bot.repository;

import ru.kulsinbai.bot.dto.CommunicationSourceDto;
import ru.kulsinbai.bot.dto.LossReasonDto;
import ru.kulsinbai.bot.dto.SalesMetricsDto;

import java.time.LocalDate;
import java.util.List;

/**
 * Репозиторий отчётов из ClickHouse.
 * Все даты фильтруются в указанной timezone (например Asia/Yekaterinburg).
 */
public interface ReportRepository {

    /**
     * Обращения по created_at и source за период.
     */
    List<CommunicationSourceDto> getCommunicationsBySource(
        String clientId,
        long pipelineId,
        LocalDate startDate,
        LocalDate endDate,
        String timezone
    );

    /**
     * Продажи и отказы по closed_at за период.
     */
    SalesMetricsDto getSalesMetrics(
        String clientId,
        long pipelineId,
        LocalDate startDate,
        LocalDate endDate,
        String timezone
    );

    /**
     * Причины отказов с join к loss_reasons_dim_v2 за период.
     */
    List<LossReasonDto> getLossReasons(
        String clientId,
        long pipelineId,
        LocalDate startDate,
        LocalDate endDate,
        String timezone
    );
}
