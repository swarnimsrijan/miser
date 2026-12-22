package com.miser.moneyTracker.rules;

import com.miser.moneyTracker.model.GoalRow;
import com.miser.moneyTracker.model.enums.GoalStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Projects goal completion months given a monthly amount available for goals. */
public final class GoalProjection {

    private GoalProjection() {
    }

    public static Map<Long, YearMonth> project(List<GoalRow> goals, BigDecimal monthlySavings, YearMonth start) {
        Map<Long, YearMonth> result = new HashMap<>();
        BigDecimal monthsUsed = BigDecimal.ZERO;
        List<GoalRow> ordered = new ArrayList<>();
        for (GoalRow goal : goals) if (goal.status() == GoalStatus.ACTIVE) ordered.add(goal);
        ordered.sort(Comparator.comparingInt(GoalRow::priority)
                .thenComparing(g -> g.targetDate() != null ? g.targetDate() : LocalDate.MAX));
        for (GoalRow goal : ordered) {
            BigDecimal remaining = goal.target().subtract(goal.saved()).max(BigDecimal.ZERO);
            if (remaining.signum() == 0) {
                result.put(goal.id(), start);
                continue;
            }
            if (monthlySavings.signum() <= 0) {
                result.put(goal.id(), null);
                continue;
            }
            monthsUsed = monthsUsed.add(remaining.divide(monthlySavings, 4, RoundingMode.HALF_UP));
            result.put(goal.id(), start.plusMonths(monthsUsed.setScale(0, RoundingMode.CEILING).longValue()));
        }
        return result;
    }
}
