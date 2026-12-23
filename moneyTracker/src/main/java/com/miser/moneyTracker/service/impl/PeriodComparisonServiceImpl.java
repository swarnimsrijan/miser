package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.dto.response.CategoryComparison;
import com.miser.moneyTracker.dto.response.Change;
import com.miser.moneyTracker.dto.response.PeriodComparisonResponse;
import com.miser.moneyTracker.dto.response.PeriodPoint;
import com.miser.moneyTracker.dto.response.PeriodTotals;
import com.miser.moneyTracker.dto.response.SubCategoryComparison;
import com.miser.moneyTracker.dto.response.Timeline;
import com.miser.moneyTracker.dto.response.TimelineBucket;
import com.miser.moneyTracker.model.BucketSpend;
import com.miser.moneyTracker.model.BucketSpendIncome;
import com.miser.moneyTracker.model.CategoryComparisonRow;
import com.miser.moneyTracker.model.DateSpan;
import com.miser.moneyTracker.model.PeriodSpans;
import com.miser.moneyTracker.model.SpendIncome;
import com.miser.moneyTracker.model.enums.ComparePeriod;
import com.miser.moneyTracker.model.enums.Granularity;
import com.miser.moneyTracker.repository.PeriodComparisonRepository;
import com.miser.moneyTracker.rules.ComparisonSpans;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.PeriodComparisonService;
import com.miser.moneyTracker.util.MoneyUtils;

import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.UnaryOperator;

@Timed(value = "miser.query", description = "Service method latency (reads and reports)")
@Service
@RequiredArgsConstructor
public class PeriodComparisonServiceImpl implements PeriodComparisonService {

    public static final int HISTORY = 6;

    private final PeriodComparisonRepository repository;
    private final CurrentUserService currentUser;

    @Transactional(readOnly = true)
    @Override
    public PeriodComparisonResponse compare(ComparePeriod period, LocalDate date) {
        long userId = currentUser.getCurrentUserId();
        LocalDate day = date != null ? date : LocalDate.now();
        PeriodSpans spans = ComparisonSpans.of(period, day);
        DateSpan cur = spans.first();
        DateSpan prev = spans.second();
        PeriodTotals current = totals(userId, cur);
        PeriodTotals previous = totals(userId, prev);
        return PeriodComparisonResponse.builder()
                .period(period)
                .current(current)
                .previous(previous)
                .spentChange(change(current.spent(), previous.spent()))
                .incomeChange(change(current.income(), previous.income()))
                .categories(categories(userId, cur, prev))
                .history(history(userId, period, day))
                .build();
    }

    @Transactional(readOnly = true)
    @Override
    public Timeline timeline(LocalDate from, LocalDate to) {
        if (to.isBefore(from)) throw new IllegalArgumentException("to must not be before from");
        if (ChronoUnit.DAYS.between(from, to) > 366L * 10) throw new IllegalArgumentException("Pick at most ten years");
        long userId = currentUser.getCurrentUserId();

        Granularity g = ComparisonSpans.granularity(from, to);
        String unit = switch (g) {
            case DAY -> "day";
            case WEEK -> "week";
            case MONTH -> "month";
        };
        Map<LocalDate, SpendIncome> rows = new LinkedHashMap<>();
        for (BucketSpendIncome row : repository.spendAndIncomeBy(unit, userId, from, to)) {
            rows.put(row.start(), new SpendIncome(row.spent(), row.income()));
        }
        // Every step in the range, empty ones too, each clipped to the range.
        UnaryOperator<LocalDate> step = switch (g) {
            case DAY -> d -> d.plusDays(1);
            case WEEK -> d -> d.plusWeeks(1);
            case MONTH -> d -> d.plusMonths(1);
        };
        LocalDate first = switch (g) {
            case DAY -> from;
            case WEEK -> ComparisonSpans.startOf(ComparePeriod.WEEK, from);
            case MONTH -> from.withDayOfMonth(1);
        };
        List<TimelineBucket> buckets = new ArrayList<>();
        for (LocalDate start = first; !start.isAfter(to); start = step.apply(start)) {
            SpendIncome si = rows.getOrDefault(start, new SpendIncome(BigDecimal.ZERO, BigDecimal.ZERO));
            LocalDate end = step.apply(start).minusDays(1);
            buckets.add(TimelineBucket.builder()
                    .from(start.isAfter(from) ? start : from)
                    .to(end.isBefore(to) ? end : to)
                    .spent(si.spent())
                    .income(si.income())
                    .build());
        }
        return Timeline.builder().from(from).to(to).granularity(g).buckets(buckets).build();
    }

    private PeriodTotals totals(long userId, DateSpan span) {
        return repository.totals(userId, span.start(), span.endInclusive());
    }

    private List<CategoryComparison> categories(long userId, DateSpan cur, DateSpan prev) {
        List<CategoryComparisonRow> rows = repository.categoryComparison(userId,
                cur.start(), cur.endInclusive(), prev.start(), prev.endInclusive());
        Map<CategoryKey, List<CategoryComparisonRow>> byCategory = new LinkedHashMap<>();
        for (CategoryComparisonRow row : rows) {
            byCategory.computeIfAbsent(new CategoryKey(row.categoryId(), row.category()), k -> new ArrayList<>()).add(row);
        }
        List<CategoryComparison> result = new ArrayList<>();
        byCategory.forEach((cat, catRows) -> {
            BigDecimal now = MoneyUtils.sum(catRows.stream().map(CategoryComparisonRow::now).toList());
            BigDecimal before = MoneyUtils.sum(catRows.stream().map(CategoryComparisonRow::before).toList());
            List<SubCategoryComparison> subs = new ArrayList<>(catRows.stream().map(it -> SubCategoryComparison.builder()
                    .subCategoryId(it.subCategoryId())
                    .subCategory(it.subCategory() != null ? it.subCategory() : "No subcategory")
                    .current(it.now())
                    .previous(it.before())
                    .change(change(it.now(), it.before()))
                    .build()).toList());
            subs.sort(Comparator.comparing(SubCategoryComparison::current, Comparator.reverseOrder())
                    .thenComparing(SubCategoryComparison::previous, Comparator.reverseOrder()));
            result.add(CategoryComparison.builder()
                    .categoryId(cat.id())
                    .category(cat.name())
                    .current(now)
                    .previous(before)
                    .change(change(now, before))
                    .subCategories(subs)
                    .build());
        });
        result.sort(Comparator.comparing(CategoryComparison::current, Comparator.reverseOrder())
                .thenComparing(CategoryComparison::previous, Comparator.reverseOrder()));
        return result;
    }

    private List<PeriodPoint> history(long userId, ComparePeriod period, LocalDate date) {
        LocalDate thisStart = ComparisonSpans.startOf(period, date);
        List<LocalDate> starts = new ArrayList<>();
        LocalDate s = thisStart;
        for (int i = 0; i < HISTORY + 1; i++) {
            starts.add(s);
            s = ComparisonSpans.minusOne(period, s);
        }
        Collections.reverse(starts);
        String unit = period.name().toLowerCase(Locale.ROOT);
        Map<LocalDate, BigDecimal> spent = new LinkedHashMap<>();
        for (BucketSpend row : repository.spendBy(unit, userId, starts.get(0), date)) spent.put(row.start(), row.spent());
        List<PeriodPoint> points = new ArrayList<>();
        for (LocalDate start : starts) {
            LocalDate end = start.equals(thisStart) ? date : ComparisonSpans.endOf(period, start);
            points.add(PeriodPoint.builder().from(start).to(end).spent(spent.getOrDefault(start, BigDecimal.ZERO)).build());
        }
        return points;
    }

    private static Change change(BigDecimal now, BigDecimal before) {
        return Change.builder()
                .amount(now.subtract(before))
                .percent(before.signum() == 0 ? null
                        : now.subtract(before).multiply(MoneyUtils.HUNDRED).divide(before, 1, RoundingMode.HALF_UP))
                .build();
    }

    private record CategoryKey(Long id, String name) {
    }
}
