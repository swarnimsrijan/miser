package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.dto.response.MonthlySeries;
import com.miser.moneyTracker.dto.response.SpendingHistory;
import com.miser.moneyTracker.model.CategoryMonthTotal;
import com.miser.moneyTracker.repository.SpendingSeriesRepository;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.SpendingAnalyticsService;
import com.miser.moneyTracker.service.SpendingSeriesService;

import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Timed(value = "miser.query", description = "Service method latency (reads and reports)")
@Service
@RequiredArgsConstructor
public class SpendingSeriesServiceImpl implements SpendingSeriesService {

    private final SpendingSeriesRepository spendingSeriesRepository;
    private final SpendingAnalyticsService spendingAnalyticsService;
    private final CurrentUserService currentUserService;

    /** One category's label and monthly net spend. */
    private record CategoryValues(String label, double[] values) {
    }

    @Transactional(readOnly = true)
    @Override
    public SpendingHistory history(int months) {
        return history(currentUserService.getCurrentUserId(), months, LocalDate.now());
    }

    @Transactional(readOnly = true)
    @Override
    public SpendingHistory history(long userId, int months, LocalDate today) {
        if (months < 1 || months > 120) throw new IllegalArgumentException("months must be between 1 and 120");
        YearMonth to = spendingAnalyticsService.anchorMonth(userId);
        YearMonth from = to.minusMonths((long) months - 1);
        List<YearMonth> window = new ArrayList<>();
        for (YearMonth m = from; !m.isAfter(to); m = m.plusMonths(1)) window.add(m);
        Map<YearMonth, Integer> index = new HashMap<>();
        for (int i = 0; i < window.size(); i++) index.put(window.get(i), i);

        List<CategoryMonthTotal> rows = spendingSeriesRepository.findCategoryMonthTotals(userId, from.atDay(1),
                to.atEndOfMonth());

        // A category with any debit in the window is a spend category: its credits are refunds.
        Set<Long> spendCategories = new LinkedHashSet<>();
        for (CategoryMonthTotal r : rows) if (r.debit() > 0) spendCategories.add(r.categoryId());
        double[] income = new double[window.size()];
        double[] expense = new double[window.size()];
        Map<Long, CategoryValues> byCategory = new LinkedHashMap<>();
        for (CategoryMonthTotal r : rows) {
            Integer i = index.get(r.month());
            if (i == null) continue;
            if (spendCategories.contains(r.categoryId())) {
                CategoryValues values = byCategory.computeIfAbsent(r.categoryId(), id -> new CategoryValues(
                        r.category() != null ? r.category() : "Uncategorized", new double[window.size()]));
                values.values()[i] += r.debit() - r.credit();
            } else {
                income[i] += r.credit();
            }
        }
        List<MonthlySeries> categories = new ArrayList<>();
        byCategory.forEach((id, category) -> {
            List<Double> values = new ArrayList<>();
            for (double v : category.values()) values.add(round2(v < 0.0 ? 0.0 : v));
            MonthlySeries series = new MonthlySeries(id == null ? "category:uncategorized" : "category:" + id,
                    category.label(), id, window, values);
            if (series.total() > 0) categories.add(series);
        });
        categories.sort(Comparator.comparingDouble(MonthlySeries::total).reversed());
        for (MonthlySeries c : categories) {
            for (int i = 0; i < c.values().size(); i++) expense[i] += c.values().get(i);
        }

        return SpendingHistory.builder()
                .from(from)
                .to(to)
                .lastMonthPartial(to.equals(YearMonth.from(today)) && today.getDayOfMonth() < today.lengthOfMonth())
                .income(new MonthlySeries("income", "Income", null, window, rounded(income)))
                .expense(new MonthlySeries("expense", "Spending", null, window, rounded(expense)))
                .categories(categories)
                .build();
    }

    private static List<Double> rounded(double[] values) {
        List<Double> result = new ArrayList<>();
        for (double v : values) result.add(round2(v));
        return result;
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
