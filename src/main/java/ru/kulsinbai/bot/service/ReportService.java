package ru.kulsinbai.bot.service;

import org.springframework.stereotype.Service;
import ru.kulsinbai.bot.config.ReportAppProperties;
import ru.kulsinbai.bot.dto.*;
import ru.kulsinbai.bot.model.ReportPeriod;
import ru.kulsinbai.bot.model.ReportType;
import ru.kulsinbai.bot.repository.ReportRepository;
import ru.kulsinbai.bot.util.ReportFormatUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.List;

/**
 * Сервис отчётов. Для YESTERDAY (/today), WEEK (/week), PREV_WEEK (/prevweek), MONTH (/month) и PREV_MONTH (/prevmonth) строит полный отчёт из ClickHouse по воронкам.
 * Остальные типы — заглушка с периодом.
 */
@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final ReportPeriodService reportPeriodService;
    private final ReportAppProperties appProperties;

    public ReportService(
            ReportRepository reportRepository,
            ReportPeriodService reportPeriodService,
            ReportAppProperties appProperties
    ) {
        this.reportRepository = reportRepository;
        this.reportPeriodService = reportPeriodService;
        this.appProperties = appProperties;
    }

    /**
     * Возвращает отчёт. Для YESTERDAY, WEEK, PREV_WEEK, MONTH и PREV_MONTH — полный отчёт из ClickHouse;
     * для остальных типов — заглушка с датами периода.
     */
    public ReportResponse getReport(ReportType type) {
        LocalDate referenceDate = LocalDate.now().minusDays(1);
        ReportPeriod period = reportPeriodService.getPeriod(type, referenceDate);

        if (type == ReportType.YESTERDAY || type == ReportType.WEEK || type == ReportType.PREV_WEEK
                || type == ReportType.MONTH || type == ReportType.PREV_MONTH) {
            return buildFullReport(period.startDate(), period.endDate());
        }

        String content = "Отчет за " + type.getReportLabel() + ": "
                + ReportFormatUtils.formatDateRange(period.startDate(), period.endDate());
        return new ReportResponse(content);
    }

    /**
     * Строит полный отчёт из ClickHouse за период [start, end] по всем воронкам.
     * Используется для /today, /week, /prevweek, /month и /prevmonth.
     */
    private ReportResponse buildFullReport(LocalDate start, LocalDate end) {
        String clientId = appProperties.getClientId();
        if (clientId == null || clientId.isBlank()) {
            return new ReportResponse("Настройте app.client-id в конфигурации.");
        }

        String timezone = appProperties.getTimezone();
        String dateStr = ReportFormatUtils.formatDateRange(start, end);

        StringBuilder sb = new StringBuilder();
        sb.append("📊 Отчёт за ").append(dateStr).append("\n\n");

        long totalCommunications = 0;
        long totalWonCount = 0;
        BigDecimal totalWonSum = BigDecimal.ZERO;
        long totalLostCount = 0;

        for (Map.Entry<String, String> entry : appProperties.getPipelines().entrySet()) {
            long pipelineId = Long.parseLong(entry.getKey());
            String pipelineName = entry.getValue();

            List<CommunicationSourceDto> comms = reportRepository.getCommunicationsBySource(
                    clientId, pipelineId, start, end, timezone);
            SalesMetricsDto sales = reportRepository.getSalesMetrics(
                    clientId, pipelineId, start, end, timezone);
            List<LossReasonDto> reasons = reportRepository.getLossReasons(
                    clientId, pipelineId, start, end, timezone);

            PipelineReportDto dto = new PipelineReportDto(pipelineName, comms, sales, reasons);
            appendPipelineBlock(sb, dto);

            totalCommunications += comms.stream().mapToLong(CommunicationSourceDto::count).sum();
            totalWonCount += sales.wonCount();
            totalWonSum = totalWonSum.add(sales.wonSum() != null ? sales.wonSum() : BigDecimal.ZERO);
            totalLostCount += sales.lostCount();
        }

        sb.append("\n📌 Итого по всем воронкам\n");
        sb.append("Обращения: ").append(totalCommunications).append("\n");
        sb.append("✅ Успешно: ").append(ReportFormatUtils.pluralizeDeals(totalWonCount)).append("\n");
        sb.append("💰 Выручка: ").append(ReportFormatUtils.formatMoney(totalWonSum)).append("\n");
        sb.append("❌ Нереализовано: ").append(ReportFormatUtils.pluralizeDeals(totalLostCount)).append("\n");

        return new ReportResponse(sb.toString());
    }

    private void appendPipelineBlock(StringBuilder sb, PipelineReportDto dto) {
        sb.append("📌 ").append(dto.pipelineName()).append("\n\n");

        List<CommunicationSourceDto> comms = dto.communications();
        sb.append("Обращения:\n");
        if (comms.isEmpty()) {
            sb.append("— нет данных\n");
        } else {
            for (CommunicationSourceDto c : comms) {
                sb.append("• ").append(c.source()).append(" — ").append(c.count()).append("\n");
            }
        }
        long commTotal = comms.stream().mapToLong(CommunicationSourceDto::count).sum();
        sb.append("Итого: ").append(commTotal).append(" обращений\n\n");

        SalesMetricsDto s = dto.salesMetrics();
        sb.append("Продажи (amoCRM):\n");
        sb.append("✅ Успешно — ").append(ReportFormatUtils.pluralizeDeals(s.wonCount())).append("\n");
        sb.append("💰 Выручка — ").append(ReportFormatUtils.formatMoney(s.wonSum())).append("\n\n");

        sb.append("❌ Нереализовано:\n");
        sb.append("• ").append(ReportFormatUtils.pluralizeDeals(s.lostCount())).append("\n");
        if (s.lostBudgetUnknownCount() > 0 && !s.hasKnownLostSum()) {
            sb.append("💸 Потенциально недополучено — неизвестно (бюджет не указан)\n");
        } else if (s.hasKnownLostSum()) {
            sb.append("💸 Потенциально недополучено — ~").append(ReportFormatUtils.formatMoney(s.lostSum())).append("\n");
        } else {
            sb.append("💸 Потенциально недополучено — ~").append(ReportFormatUtils.formatMoney(BigDecimal.ZERO)).append("\n");
        }

        sb.append("\nПричины отказов:\n");
        List<LossReasonDto> reasons = dto.lossReasons();
        if (reasons.isEmpty()) {
            sb.append("— нет данных\n");
        } else {
            for (LossReasonDto r : reasons) {
                if (r.hasSum()) {
                    sb.append("— ").append(r.reason()).append(" — ").append(r.count()).append(" (≈ ").append(ReportFormatUtils.formatMoney(r.sumPrice())).append(")\n");
                } else {
                    sb.append("— ").append(r.reason()).append(" — ").append(r.count()).append("\n");
                }
            }
        }
        sb.append("\n");
    }
}
