package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.dto.response.BrandSpend;
import com.miser.moneyTracker.dto.response.CategoryBreakdown;
import com.miser.moneyTracker.dto.response.MethodSpend;
import com.miser.moneyTracker.dto.response.MonthSourceSpend;
import com.miser.moneyTracker.dto.response.MonthlyBySource;
import com.miser.moneyTracker.dto.response.SourceMonthSpend;
import com.miser.moneyTracker.dto.response.SpendSource;
import com.miser.moneyTracker.dto.response.SpendingBreakdown;
import com.miser.moneyTracker.dto.response.SubCategorySpend;
import com.miser.moneyTracker.dto.response.UpiHandle;
import com.miser.moneyTracker.dto.response.UpiSourceSpend;
import com.miser.moneyTracker.model.CategorySpendRow;
import com.miser.moneyTracker.model.MonthSourceCell;
import com.miser.moneyTracker.model.SourceSpend;
import com.miser.moneyTracker.model.SourceUpiHandle;
import com.miser.moneyTracker.repository.SpendingBreakdownRepository;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.SpendingBreakdownService;
import com.miser.moneyTracker.util.MoneyUtils;

import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
public class SpendingBreakdownServiceImpl implements SpendingBreakdownService {

    private static final Comparator<String> NULLS_FIRST = Comparator.nullsFirst(Comparator.naturalOrder());

    private final SpendingBreakdownRepository repository;
    private final CurrentUserService currentUser;

    @Transactional(readOnly = true)
    @Override
    public SpendingBreakdown breakdown(LocalDate from, LocalDate to) {
        LocalDate start = from != null ? from : YearMonth.now().atDay(1);
        LocalDate end = to != null ? to : LocalDate.now();
        if (end.isBefore(start)) throw new IllegalArgumentException("to must not be before from");
        long userId = currentUser.getCurrentUserId();

        List<SpendSource> sources = sources(userId, start, end);
        List<MethodSpend> methods = repository.spendByMethod(userId, start, end);
        List<CategorySpendRow> rows = repository.spendByCategory(userId, start, end);

        Map<Key, List<CategorySpendRow>> byCategory = new LinkedHashMap<>();
        for (CategorySpendRow row : rows) {
            byCategory.computeIfAbsent(new Key(row.categoryId(), row.category()), k -> new ArrayList<>()).add(row);
        }
        List<CategoryBreakdown> categories = new ArrayList<>();
        byCategory.forEach((cat, catRows) -> {
            Map<Key, List<CategorySpendRow>> bySub = new LinkedHashMap<>();
            for (CategorySpendRow row : catRows) {
                String sub = row.subCategory() != null ? row.subCategory() : "No subcategory";
                bySub.computeIfAbsent(new Key(row.subCategoryId(), sub), k -> new ArrayList<>()).add(row);
            }
            List<SubCategorySpend> subs = new ArrayList<>();
            bySub.forEach((sub, subRows) -> {
                List<BrandSpend> brands = new ArrayList<>(subRows.stream()
                        .filter(it -> it.brand() != null)
                        .map(it -> BrandSpend.builder().brand(it.brand()).spent(it.spent()).transactionCount(it.count()).build())
                        .toList());
                brands.sort(Comparator.comparing(BrandSpend::spent, Comparator.reverseOrder()));
                subs.add(SubCategorySpend.builder()
                        .subCategoryId(sub.id())
                        .subCategory(sub.name())
                        .spent(MoneyUtils.sum(subRows.stream().map(CategorySpendRow::spent).toList()))
                        .transactionCount(subRows.stream().mapToLong(CategorySpendRow::count).sum())
                        .brands(brands)
                        .build());
            });
            subs.sort(Comparator.comparing(SubCategorySpend::spent, Comparator.reverseOrder()));
            categories.add(CategoryBreakdown.builder()
                    .categoryId(cat.id())
                    .category(cat.name())
                    .spent(MoneyUtils.sum(catRows.stream().map(CategorySpendRow::spent).toList()))
                    .transactionCount(catRows.stream().mapToLong(CategorySpendRow::count).sum())
                    .subCategories(subs)
                    .build());
        });
        categories.sort(Comparator.comparing(CategoryBreakdown::spent, Comparator.reverseOrder()));

        return SpendingBreakdown.builder()
                .from(start)
                .to(end)
                .totalSpent(MoneyUtils.sum(categories.stream().map(CategoryBreakdown::spent).toList()))
                .sources(sources)
                .methods(methods)
                .upi(upi(userId, start, end, sources))
                .categories(categories)
                .build();
    }

    /** UPI spend per account/card, plus every source that has a UPI ID even if nothing was spent. */
    private List<UpiSourceSpend> upi(long userId, LocalDate from, LocalDate to, List<SpendSource> sources) {
        Map<String, SourceSpend> spend = new LinkedHashMap<>();
        for (SourceSpend s : repository.upiSpendBySource(userId, from, to)) spend.put(s.key(), s);
        Map<String, List<UpiHandle>> handles = new LinkedHashMap<>();
        for (SourceUpiHandle h : repository.findUpiHandles(userId)) {
            handles.computeIfAbsent(h.sourceKey(), k -> new ArrayList<>()).add(h.handle());
        }
        Map<String, String> names = new HashMap<>();
        for (SpendSource s : sources) names.put(s.key(), s.name());

        Set<String> keys = new LinkedHashSet<>(spend.keySet());
        keys.addAll(handles.keySet());
        List<UpiSourceSpend> result = new ArrayList<>();
        for (String key : keys) {
            String name = names.get(key);
            if (name == null) continue;
            SourceSpend s = spend.get(key);
            result.add(UpiSourceSpend.builder()
                    .sourceKey(key)
                    .sourceName(name)
                    .spent(s != null ? s.spent() : BigDecimal.ZERO)
                    .transactionCount(s != null ? s.count() : 0L)
                    .upiIds(handles.getOrDefault(key, List.of()))
                    .build());
        }
        result.sort(Comparator.comparing(UpiSourceSpend::spent, Comparator.reverseOrder())
                .thenComparing(UpiSourceSpend::sourceName, NULLS_FIRST));
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public MonthlyBySource monthlyBySource(int months) {
        if (months < 1 || months > 36) throw new IllegalArgumentException("months must be between 1 and 36");
        return monthlyBySource(currentUser.getCurrentUserId(), months, LocalDate.now());
    }

    private MonthlyBySource monthlyBySource(long userId, int months, LocalDate today) {
        YearMonth last = YearMonth.from(today);
        YearMonth first = last.minusMonths(months - 1L);
        LocalDate from = first.atDay(1);
        LocalDate to = last.atEndOfMonth();
        Map<YearMonth, List<MonthSourceCell>> byMonth = new LinkedHashMap<>();
        for (MonthSourceCell cell : repository.spendByMonthAndSource(userId, from, to)) {
            byMonth.computeIfAbsent(cell.month(), k -> new ArrayList<>()).add(cell);
        }
        List<MonthSourceSpend> list = new ArrayList<>();
        for (YearMonth ym = first; !ym.isAfter(last); ym = ym.plusMonths(1)) {
            List<SourceMonthSpend> parts = new ArrayList<>(byMonth.getOrDefault(ym, List.of()).stream()
                    .map(it -> SourceMonthSpend.builder().key(it.key()).spent(it.spent()).build())
                    .toList());
            parts.sort(Comparator.comparing(SourceMonthSpend::spent, Comparator.reverseOrder()));
            list.add(MonthSourceSpend.builder()
                    .month(ym.toString())
                    .spent(MoneyUtils.sum(parts.stream().map(SourceMonthSpend::spent).toList()))
                    .sources(parts)
                    .build());
        }
        return MonthlyBySource.builder().sources(sources(userId, from, to)).months(list).build();
    }

    /** Every account and card of the user with its spend in the period, biggest first. */
    private List<SpendSource> sources(long userId, LocalDate from, LocalDate to) {
        List<SpendSource> sources = new ArrayList<>(repository.sources(userId, from, to));
        sources.sort(Comparator.comparing(SpendSource::spent, Comparator.reverseOrder())
                .thenComparing(SpendSource::name, NULLS_FIRST));
        return sources;
    }

    private record Key(Long id, String name) {
    }
}
