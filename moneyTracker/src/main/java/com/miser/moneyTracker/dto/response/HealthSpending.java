package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Healthy, unhealthy and neutral spending for the month so far (or a finished
 * month), compared with the same span of the month before.
 */
@Builder
public record HealthSpending(
        LocalDate from,
        LocalDate to,
        LocalDate previousFrom,
        LocalDate previousTo,
        BigDecimal healthy,
        BigDecimal unhealthy,
        BigDecimal neutral,
        BigDecimal total,
        /** Unhealthy share of all spending, in percent to one decimal; null when nothing was spent. */
        BigDecimal unhealthyShare,
        Change healthyChange,
        Change unhealthyChange,
        /** Unhealthy spending by sub-category, largest first. */
        List<HealthItem> topUnhealthy,
        /** Healthy spending by sub-category, largest first. */
        List<HealthItem> topHealthy) {
}
