package com.miser.moneyTracker.rules;

import com.miser.moneyTracker.dto.response.Change;
import com.miser.moneyTracker.util.MoneyUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** The change from one period's amount to another's, as used by every comparison. */
public final class Changes {

    private Changes() {
    }

    /** {@code now - before}, and the percent change to one decimal (null when there was nothing before). */
    public static Change of(BigDecimal now, BigDecimal before) {
        return Change.builder()
                .amount(now.subtract(before))
                .percent(before.signum() == 0 ? null
                        : now.subtract(before).multiply(MoneyUtils.HUNDRED).divide(before, 1, RoundingMode.HALF_UP))
                .build();
    }
}
