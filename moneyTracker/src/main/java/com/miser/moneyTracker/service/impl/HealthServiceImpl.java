package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.audit.Audited;
import com.miser.moneyTracker.dto.response.HealthItem;
import com.miser.moneyTracker.dto.response.HealthLabelResponse;
import com.miser.moneyTracker.dto.response.HealthSpending;
import com.miser.moneyTracker.exception.ResourceNotFoundException;
import com.miser.moneyTracker.model.DateSpan;
import com.miser.moneyTracker.model.HealthSpendRow;
import com.miser.moneyTracker.model.PeriodSpans;
import com.miser.moneyTracker.model.enums.ComparePeriod;
import com.miser.moneyTracker.model.enums.HealthLabel;
import com.miser.moneyTracker.repository.HealthRepository;
import com.miser.moneyTracker.rules.Changes;
import com.miser.moneyTracker.rules.ComparisonSpans;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.HealthService;
import com.miser.moneyTracker.util.MoneyUtils;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** Implements {@link HealthService}. */
@Timed(value = "miser.query", description = "Service method latency (reads and reports)")
@Service
@RequiredArgsConstructor
public class HealthServiceImpl implements HealthService {

    /** How many sub-categories the card lists on each side. */
    static final int TOP = 5;

    private final HealthRepository repository;
    private final CurrentUserService currentUser;

    @Override
    @Transactional(readOnly = true)
    public List<HealthLabelResponse> labels() {
        return repository.findLabels(currentUser.getCurrentUserId());
    }

    @Override
    @Transactional
    @Audited(value = "health_label.set", resourceId = "subCategoryId")
    public HealthLabelResponse setLabel(long subCategoryId, HealthLabel label) {
        long userId = currentUser.getCurrentUserId();
        HealthLabelResponse existing = require(userId, subCategoryId);
        if (label == existing.defaultLabel()) {
            repository.deleteLabel(userId, subCategoryId); // the default needs no override
        } else {
            repository.saveLabel(userId, subCategoryId, label);
        }
        return repository.findLabel(userId, subCategoryId);
    }

    @Override
    @Transactional
    @Audited(value = "health_label.reset", resourceId = "subCategoryId")
    public HealthLabelResponse resetLabel(long subCategoryId) {
        long userId = currentUser.getCurrentUserId();
        require(userId, subCategoryId);
        repository.deleteLabel(userId, subCategoryId);
        return repository.findLabel(userId, subCategoryId);
    }

    @Override
    @Transactional(readOnly = true)
    public HealthSpending spending(LocalDate date) {
        long userId = currentUser.getCurrentUserId();
        PeriodSpans spans = ComparisonSpans.of(ComparePeriod.MONTH, date != null ? date : LocalDate.now());
        DateSpan cur = spans.first();
        DateSpan prev = spans.second();
        List<HealthSpendRow> rows = repository.spending(userId, cur.start(), cur.endInclusive(),
                prev.start(), prev.endInclusive());

        BigDecimal healthy = sum(rows, HealthLabel.HEALTHY, false);
        BigDecimal unhealthy = sum(rows, HealthLabel.UNHEALTHY, false);
        BigDecimal neutral = sum(rows, HealthLabel.NEUTRAL, false);
        BigDecimal total = healthy.add(unhealthy).add(neutral);
        return HealthSpending.builder()
                .from(cur.start())
                .to(cur.endInclusive())
                .previousFrom(prev.start())
                .previousTo(prev.endInclusive())
                .healthy(healthy)
                .unhealthy(unhealthy)
                .neutral(neutral)
                .total(total)
                .unhealthyShare(total.signum() == 0 ? null
                        : unhealthy.multiply(MoneyUtils.HUNDRED).divide(total, 1, RoundingMode.HALF_UP))
                .healthyChange(Changes.of(healthy, sum(rows, HealthLabel.HEALTHY, true)))
                .unhealthyChange(Changes.of(unhealthy, sum(rows, HealthLabel.UNHEALTHY, true)))
                .topUnhealthy(top(rows, HealthLabel.UNHEALTHY))
                .topHealthy(top(rows, HealthLabel.HEALTHY))
                .build();
    }

    private HealthLabelResponse require(long userId, long subCategoryId) {
        HealthLabelResponse label = repository.findLabel(userId, subCategoryId);
        if (label == null) throw new ResourceNotFoundException("Sub-category not found");
        return label;
    }

    private static BigDecimal sum(List<HealthSpendRow> rows, HealthLabel label, boolean previous) {
        return rows.stream().filter(r -> r.label() == label)
                .map(previous ? HealthSpendRow::previous : HealthSpendRow::spent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static List<HealthItem> top(List<HealthSpendRow> rows, HealthLabel label) {
        return rows.stream()
                .filter(r -> r.label() == label && r.spent().signum() > 0)
                .sorted(Comparator.comparing(HealthSpendRow::spent).reversed()
                        .thenComparing(r -> r.subCategory() == null ? "" : r.subCategory()))
                .limit(TOP)
                .map(r -> HealthItem.builder()
                        .categoryId(r.categoryId())
                        .category(r.category())
                        .subCategoryId(r.subCategoryId())
                        .subCategory(r.subCategory())
                        .spent(r.spent())
                        .previous(r.previous())
                        .transactionCount(r.transactionCount())
                        .build())
                .toList();
    }
}
