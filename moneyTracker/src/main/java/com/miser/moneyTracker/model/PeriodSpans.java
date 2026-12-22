package com.miser.moneyTracker.model;

import lombok.Builder;

/** The two spans a period comparison looks at: {@code first} is the current one, {@code second} the previous. */
@Builder
public record PeriodSpans(
        DateSpan first,
        DateSpan second) {
}
