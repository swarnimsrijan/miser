package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.util.List;

/** Spend per month, split by account/card; {@code sources} lists every account and card, even without spend. */
@Builder
public record MonthlyBySource(
        List<SpendSource> sources,
        List<MonthSourceSpend> months) {
}
