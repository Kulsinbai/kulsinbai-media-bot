package ru.kulsinbai.bot.dto;

import java.math.BigDecimal;

/**
 * Причина отказа с количеством и суммой (из join к loss_reasons_dim_v2).
 */
public record LossReasonDto(String reason, long count, BigDecimal sumPrice) {
    public boolean hasSum() {
        return sumPrice != null && sumPrice.signum() != 0;
    }
}
