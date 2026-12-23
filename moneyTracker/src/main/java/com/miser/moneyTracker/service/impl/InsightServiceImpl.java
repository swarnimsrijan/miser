package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.dto.response.BudgetStatus;
import com.miser.moneyTracker.dto.response.GoalResponse;
import com.miser.moneyTracker.dto.response.RecurringPayment;
import com.miser.moneyTracker.dto.response.Tip;
import com.miser.moneyTracker.model.Baseline;
import com.miser.moneyTracker.model.CategorySpend;
import com.miser.moneyTracker.model.enums.TipSeverity;
import com.miser.moneyTracker.rules.RecurringDetector;
import com.miser.moneyTracker.service.BudgetService;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.GoalService;
import com.miser.moneyTracker.service.InsightService;
import com.miser.moneyTracker.service.SpendingAnalyticsService;
import com.miser.moneyTracker.util.MoneyUtils;

import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Timed(value = "miser.query", description = "Service method latency (reads and reports)")
@Service
@RequiredArgsConstructor
public class InsightServiceImpl implements InsightService {

    private final SpendingAnalyticsService spendingAnalyticsService;
    private final BudgetService budgetService;
    private final GoalService goalService;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    @Override
    public List<RecurringPayment> recurring() {
        return recurring(currentUserService.getCurrentUserId());
    }

    @Override
    public List<RecurringPayment> recurring(long userId) {
        YearMonth anchor = spendingAnalyticsService.anchorMonth(userId);
        LocalDate asOf = anchor.atEndOfMonth();
        return RecurringDetector.detect(
                spendingAnalyticsService.debits(userId, anchor.minusMonths(11).atDay(1), asOf), asOf);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Tip> tips() {
        long userId = currentUserService.getCurrentUserId();
        YearMonth anchor = spendingAnalyticsService.anchorMonth(userId);
        List<Tip> tips = new ArrayList<>();

        for (BudgetStatus b : budgetService.status(userId, anchor, LocalDate.now())) {
            switch (b.status()) {
                case EXCEEDED -> tips.add(new Tip("BUDGET", TipSeverity.ALERT, b.category() + " budget exceeded",
                        "You spent " + b.spent() + " against a cap of " + b.monthlyLimit() + " in " + b.month() + ".",
                        b.spent().subtract(b.monthlyLimit())));
                case WARNING -> tips.add(new Tip("BUDGET", TipSeverity.WARNING,
                        b.category() + " budget at " + b.percentUsed() + "%",
                        "At this pace you'll spend about " + b.projectedSpend() + " this month (cap "
                                + b.monthlyLimit() + ").", b.projectedSpend()));
                case ON_TRACK -> {
                }
            }
        }

        // Category spikes: latest month vs the average of the three before it.
        List<CategorySpend> latest = spendingAnalyticsService.categorySpend(userId, anchor.atDay(1), anchor.atEndOfMonth());
        Map<String, BigDecimal> prior = new HashMap<>();
        for (CategorySpend c : spendingAnalyticsService.categorySpend(userId, anchor.minusMonths(3).atDay(1),
                anchor.minusMonths(1).atEndOfMonth())) {
            prior.put(c.category(), c.amount().divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP));
        }
        for (CategorySpend c : latest) {
            BigDecimal before = prior.get(c.category());
            if (before == null) continue;
            BigDecimal increase = c.amount().subtract(before);
            if (before.signum() > 0 && increase.compareTo(BigDecimal.valueOf(500)) > 0
                    && MoneyUtils.percentOf(increase, before).compareTo(BigDecimal.valueOf(25)) >= 0) {
                tips.add(new Tip("SPIKE", TipSeverity.WARNING,
                        c.category() + " up " + MoneyUtils.percentOf(increase, before) + "%",
                        c.category() + " was " + MoneyUtils.money(c.amount()) + " in " + anchor + " vs a " + before
                                + " monthly average before.", MoneyUtils.money(increase)));
            }
        }

        List<RecurringPayment> subscriptions = new ArrayList<>();
        for (RecurringPayment r : recurring(userId)) if (r.active()) subscriptions.add(r);
        if (!subscriptions.isEmpty()) {
            List<BigDecimal> monthly = new ArrayList<>();
            for (RecurringPayment r : subscriptions) monthly.add(r.monthlyEquivalent());
            BigDecimal total = MoneyUtils.money(MoneyUtils.sum(monthly));
            tips.add(new Tip("RECURRING", TipSeverity.INFO, subscriptions.size() + " recurring payments",
                    "They cost about " + total + " a month. Cancel any you no longer use.", total));
        }

        Baseline baseline = spendingAnalyticsService.baseline(userId);
        if (baseline.avgIncome().signum() > 0) {
            BigDecimal rate = MoneyUtils.percentOf(baseline.avgSavings(), baseline.avgIncome());
            if (rate.compareTo(BigDecimal.valueOf(20)) < 0) {
                BigDecimal gap = MoneyUtils.money(
                        baseline.avgIncome().multiply(new BigDecimal("0.20")).subtract(baseline.avgSavings()));
                tips.add(new Tip("SAVINGS_RATE", rate.signum() < 0 ? TipSeverity.ALERT : TipSeverity.WARNING,
                        "Savings rate " + rate + "%",
                        "Saving 20% of income would mean setting aside " + gap + " more each month.", gap));
            }
        }

        for (GoalResponse g : goalService.describe(goalService.rows(userId), baseline.avgSavings(), LocalDate.now())) {
            if (!Boolean.FALSE.equals(g.onTrack())) continue;
            tips.add(new Tip("GOAL", TipSeverity.WARNING, g.name() + " is off track",
                    "Save " + g.requiredMonthly() + " a month to reach it by " + g.targetDate() + ".",
                    g.requiredMonthly()));
        }
        tips.sort(Comparator.comparingInt(t -> t.severity().ordinal() * -1));
        return tips;
    }
}
