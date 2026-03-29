package ru.kulsinbai.bot.repository;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.kulsinbai.bot.dto.CommunicationSourceDto;
import ru.kulsinbai.bot.dto.LossReasonDto;
import ru.kulsinbai.bot.dto.SalesMetricsDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Реализация репозитория отчётов на ClickHouse.
 * Таблицы: default_db.leads_fact_actual, default_db.loss_reasons_dim_v2.
 * Даты фильтруются в переданной timezone (toDate(..., ?)).
 */
@Repository
public class ClickHouseReportRepository implements ReportRepository {

    private final JdbcTemplate jdbcTemplate;

    public ClickHouseReportRepository(@Qualifier("clickHouseJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<CommunicationSourceDto> getCommunicationsBySource(
            String clientId,
            long pipelineId,
            LocalDate startDate,
            LocalDate endDate,
            String timezone
    ) {
        String sql = """
            SELECT
              source,
              count() AS cnt
            FROM default_db.leads_fact_actual
            WHERE client_id = ?
              AND pipeline_id = ?
              AND toDate(created_at, ?) BETWEEN ? AND ?
              AND source IS NOT NULL
              AND source != ''
            GROUP BY source
            ORDER BY cnt DESC, source ASC
            """;
        return jdbcTemplate.query(sql, (rs, i) -> new CommunicationSourceDto(
                rs.getString("source"),
                rs.getLong("cnt")
        ), clientId, pipelineId, timezone, startDate, endDate);
    }

    @Override
    public SalesMetricsDto getSalesMetrics(
            String clientId,
            long pipelineId,
            LocalDate startDate,
            LocalDate endDate,
            String timezone
    ) {
        String sql = """
            SELECT
              countIf(status_id = 142) AS won_cnt,
              ifNull(sumIf(price, status_id = 142 AND price > 0), 0) AS won_sum,
              countIf(status_id = 143) AS lost_cnt,
              ifNull(sumIf(price, status_id = 143 AND price > 0), 0) AS lost_sum,
              countIf(status_id = 143 AND (price IS NULL OR price <= 0)) AS lost_budget_unknown_cnt
            FROM default_db.leads_fact_actual
            WHERE client_id = ?
              AND pipeline_id = ?
              AND closed_at IS NOT NULL
              AND toDate(closed_at, ?) BETWEEN ? AND ?
              AND status_id IN (142, 143)
            """;
        List<SalesMetricsDto> list = jdbcTemplate.query(sql, (rs, i) -> new SalesMetricsDto(
                rs.getLong("won_cnt"),
                toBigDecimal(rs.getObject("won_sum")),
                rs.getLong("lost_cnt"),
                toBigDecimal(rs.getObject("lost_sum")),
                rs.getLong("lost_budget_unknown_cnt")
        ), clientId, pipelineId, timezone, startDate, endDate);
        return list.isEmpty() ? new SalesMetricsDto(0L, BigDecimal.ZERO, 0L, BigDecimal.ZERO, 0L) : list.get(0);
    }

    @Override
    public List<LossReasonDto> getLossReasons(
            String clientId,
            long pipelineId,
            LocalDate startDate,
            LocalDate endDate,
            String timezone
    ) {
        String sql = """
            SELECT
              CASE
                WHEN l.loss_reason_id IS NULL THEN 'Причины отказов не заполнены'
                WHEN lr.loss_reason_name IS NULL OR lr.loss_reason_name = '' THEN 'Причина не найдена в справочнике'
                ELSE lr.loss_reason_name
              END AS reason,
              count() AS cnt,
              sum(l.price) AS sum_price
            FROM default_db.leads_fact_actual l
            LEFT JOIN default_db.loss_reasons_dim_v2 lr
              ON l.client_id = lr.client_id
             AND l.loss_reason_id = lr.loss_reason_id
            WHERE l.client_id = ?
              AND l.pipeline_id = ?
              AND l.closed_at IS NOT NULL
              AND toDate(l.closed_at, ?) BETWEEN ? AND ?
              AND l.status_id = 143
            GROUP BY reason
            ORDER BY cnt DESC, reason ASC
            """;
        return jdbcTemplate.query(sql, (rs, i) -> new LossReasonDto(
                rs.getString("reason"),
                rs.getLong("cnt"),
                toBigDecimal(rs.getObject("sum_price"))
        ), clientId, pipelineId, timezone, startDate, endDate);
    }

    private static BigDecimal toBigDecimal(Object v) {
        if (v == null) return BigDecimal.ZERO;
        if (v instanceof BigDecimal b) return b;
        if (v instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
        return BigDecimal.ZERO;
    }
}
