package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.dto.request.CategoryChange;
import com.miser.moneyTracker.dto.request.OneOff;
import com.miser.moneyTracker.dto.request.WhatIfRequest;
import com.miser.moneyTracker.dto.response.CategoryLine;
import com.miser.moneyTracker.dto.response.GoalEta;
import com.miser.moneyTracker.dto.response.ProjectedMonth;
import com.miser.moneyTracker.dto.response.Scenario;
import com.miser.moneyTracker.dto.response.WhatIfResponse;
import com.miser.moneyTracker.model.Baseline;
import com.miser.moneyTracker.model.CategorySpend;
import com.miser.moneyTracker.model.GoalRow;
import com.miser.moneyTracker.model.enums.GoalStatus;
import com.miser.moneyTracker.rules.GoalProjection;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.GoalService;
import com.miser.moneyTracker.service.PlannerService;
import com.miser.moneyTracker.service.SpendingAnalyticsService;
import com.miser.moneyTracker.util.MoneyUtils;

import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Timed(value = "miser.query", description = "Service method latency (reads and reports)")
@Service
@RequiredArgsConstructor
public class PlannerServiceImpl implements PlannerService {

    private final SpendingAnalyticsService spendingAnalyticsService;
    private final GoalService goalService;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    @Override
    public WhatIfResponse whatIf(WhatIfRequest request) {
        long userId = currentUserService.getCurrentUserId();
        return simulate(spendingAnalyticsService.baseline(userId), goalService.rows(userId), request, YearMonth.now());
    }

    @Override
    public WhatIfResponse simulate(Baseline baseline, List<GoalRow> goalRows, WhatIfRequest request, YearMonth start) {
        Map<Long, BigDecimal> changes = new HashMap<>();
        for (CategoryChange change : request.getCategoryChanges()) {
            changes.put(change.getCategoryId(), change.getChangePercent());
        }
        List<CategoryLine> categories = new ArrayList<>();
        for (CategorySpend c : baseline.categories()) {
            BigDecimal pct = changes.get(c.categoryId());
            if (pct == null) pct = BigDecimal.ZERO;
            categories.add(new CategoryLine(c.categoryId(), c.category(), c.amount(),
                    MoneyUtils.money(c.amount().add(percent(c.amount(), pct)))));
        }
        List<BigDecimal> deltas = new ArrayList<>();
        for (CategoryLine line : categories) deltas.add(line.scenarioMonthly().subtract(line.baselineMonthly()));
        BigDecimal expenseDelta = MoneyUtils.sum(deltas);
        BigDecimal scenarioIncome = MoneyUtils.money(baseline.avgIncome()
                .add(percent(baseline.avgIncome(), request.getIncomeChangePercent()))
                .add(request.getExtraMonthlyIncome()));
        BigDecimal scenarioExpense = MoneyUtils.money(baseline.avgExpense().add(expenseDelta).max(BigDecimal.ZERO));

        List<YearMonth> months = new ArrayList<>();
        for (int i = 0; i < request.getMonths(); i++) months.add(start.plusMonths(i));
        Map<YearMonth, List<BigDecimal>> oneOffAmounts = new LinkedHashMap<>();
        for (OneOff oneOff : request.getOneOffs()) {
            oneOffAmounts.computeIfAbsent(oneOff.getMonth(), m -> new ArrayList<>()).add(oneOff.getAmount());
        }
        Map<YearMonth, BigDecimal> oneOffsByMonth = new LinkedHashMap<>();
        oneOffAmounts.forEach((month, amounts) -> oneOffsByMonth.put(month, MoneyUtils.sum(amounts)));

        Scenario base = project(months, MoneyUtils.money(baseline.avgIncome()), MoneyUtils.money(baseline.avgExpense()),
                Map.of());
        Scenario scenario = project(months, scenarioIncome, scenarioExpense, oneOffsByMonth);

        Map<Long, YearMonth> baseEta = GoalProjection.project(goalRows, base.monthlySavings(), start);
        // One-offs shift goals too: spread their net effect over the horizon.
        Map<Long, YearMonth> scenarioEta = GoalProjection.project(goalRows,
                scenario.totalSavings().divide(BigDecimal.valueOf(request.getMonths()), 2, RoundingMode.HALF_UP), start);
        List<GoalEta> etas = new ArrayList<>();
        for (GoalRow goal : goalRows) {
            if (goal.status() != GoalStatus.ACTIVE) continue;
            etas.add(new GoalEta(goal.id(), goal.name(), goal.targetDate(), baseEta.get(goal.id()),
                    scenarioEta.get(goal.id())));
        }
        return WhatIfResponse.builder()
                .basedOn(baseline.months())
                .baseline(base)
                .scenario(scenario)
                .monthlySavingsDelta(MoneyUtils.money(scenario.monthlySavings().subtract(base.monthlySavings())))
                .categories(categories)
                .goals(etas)
                .build();
    }

    /**
     * {@code amount * percent / 100} exactly as the Kotlin BigDecimal operators did it:
     * {@code /} keeps the dividend's scale and rounds half even.
     */
    private static BigDecimal percent(BigDecimal amount, BigDecimal percent) {
        return amount.multiply(percent).divide(MoneyUtils.HUNDRED, RoundingMode.HALF_EVEN);
    }

    private static Scenario project(List<YearMonth> months, BigDecimal income, BigDecimal expense,
                                    Map<YearMonth, BigDecimal> oneOffs) {
        BigDecimal cumulative = BigDecimal.ZERO;
        List<ProjectedMonth> projected = new ArrayList<>();
        for (YearMonth m : months) {
            BigDecimal extra = oneOffs.get(m);
            if (extra == null) extra = BigDecimal.ZERO;
            BigDecimal monthIncome = extra.signum() < 0 ? income.subtract(extra) : income;
            BigDecimal monthExpense = extra.signum() > 0 ? expense.add(extra) : expense;
            BigDecimal savings = monthIncome.subtract(monthExpense);
            cumulative = cumulative.add(savings);
            projected.add(new ProjectedMonth(m, MoneyUtils.money(monthIncome), MoneyUtils.money(monthExpense),
                    MoneyUtils.money(savings), MoneyUtils.money(cumulative)));
        }
        return new Scenario(income, expense, MoneyUtils.money(income.subtract(expense)), MoneyUtils.money(cumulative),
                projected);
    }
}
