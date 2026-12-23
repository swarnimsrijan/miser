package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.model.Baseline;
import com.miser.moneyTracker.model.CategorySpend;
import com.miser.moneyTracker.model.DebitRow;
import com.miser.moneyTracker.model.MonthFlow;
import com.miser.moneyTracker.repository.SpendingAnalyticsRepository;
import com.miser.moneyTracker.service.SpendingAnalyticsService;
import com.miser.moneyTracker.util.MoneyUtils;

import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Timed(value = "miser.query", description = "Service method latency (reads and reports)")
@Service
@RequiredArgsConstructor
public class SpendingAnalyticsServiceImpl implements SpendingAnalyticsService {

    private final SpendingAnalyticsRepository spendingAnalyticsRepository;

    @Override
    public YearMonth anchorMonth(long userId) {
        return spendingAnalyticsRepository.findLatestTransactionDate(userId)
                .map(YearMonth::from).orElse(YearMonth.now());
    }

    @Override
    public List<MonthFlow> monthlyFlows(long userId, YearMonth from, YearMonth to) {
        return spendingAnalyticsRepository.findMonthlyFlows(userId, from.atDay(1), to.atEndOfMonth());
    }

    @Override
    public List<CategorySpend> categorySpend(long userId, LocalDate from, LocalDate to) {
        return spendingAnalyticsRepository.findCategorySpend(userId, from, to);
    }

    @Override
    public Baseline baseline(long userId) {
        return baseline(userId, 3);
    }

    @Override
    public Baseline baseline(long userId, int months) {
        YearMonth anchor = anchorMonth(userId);
        List<MonthFlow> flows = monthlyFlows(userId, anchor.minusMonths((long) months - 1), anchor);
        if (flows.isEmpty()) return new Baseline(List.of(), BigDecimal.ZERO, BigDecimal.ZERO, List.of());
        BigDecimal n = BigDecimal.valueOf(flows.size());
        List<CategorySpend> categories = new ArrayList<>();
        for (CategorySpend c : categorySpend(userId, flows.get(0).month().atDay(1),
                flows.get(flows.size() - 1).month().atEndOfMonth())) {
            categories.add(new CategorySpend(c.categoryId(), c.category(), c.amount().divide(n, 2, RoundingMode.HALF_UP)));
        }
        List<YearMonth> flowMonths = new ArrayList<>();
        List<BigDecimal> incomes = new ArrayList<>();
        List<BigDecimal> expenses = new ArrayList<>();
        for (MonthFlow flow : flows) {
            flowMonths.add(flow.month());
            incomes.add(flow.income());
            expenses.add(flow.expense());
        }
        return Baseline.builder()
                .months(flowMonths)
                .avgIncome(MoneyUtils.sum(incomes).divide(n, 2, RoundingMode.HALF_UP))
                .avgExpense(MoneyUtils.sum(expenses).divide(n, 2, RoundingMode.HALF_UP))
                .categories(categories)
                .build();
    }

    @Override
    public List<DebitRow> debits(long userId, LocalDate from, LocalDate to) {
        return spendingAnalyticsRepository.findDebits(userId, from, to);
    }
}
