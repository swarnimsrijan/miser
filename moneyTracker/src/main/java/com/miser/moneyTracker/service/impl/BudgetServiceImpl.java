package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.audit.Audited;
import com.miser.moneyTracker.dto.request.BudgetRequest;
import com.miser.moneyTracker.dto.response.BudgetResponse;
import com.miser.moneyTracker.dto.response.BudgetStatus;
import com.miser.moneyTracker.exception.ResourceNotFoundException;
import com.miser.moneyTracker.model.CategorySpend;
import com.miser.moneyTracker.model.enums.BudgetState;
import com.miser.moneyTracker.repository.BudgetRepository;
import com.miser.moneyTracker.service.BudgetService;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.SpendingAnalyticsService;
import com.miser.moneyTracker.util.MoneyUtils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final SpendingAnalyticsService spendingAnalyticsService;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    @Override
    public List<BudgetResponse> list() {
        return list(currentUserService.getCurrentUserId());
    }

    @Override
    public List<BudgetResponse> list(long userId) {
        return budgetRepository.findAllByUserId(userId);
    }

    @Audited(value = "budget.upsert", resourceId = "categoryId")
    @Transactional
    @Override
    public BudgetResponse upsert(long categoryId, BudgetRequest request) {
        long userId = currentUserService.getCurrentUserId();
        String category = budgetRepository.findCategoryName(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        budgetRepository.upsert(userId, categoryId, MoneyUtils.money(request.getMonthlyLimit()),
                request.getAlertThresholdPercent());
        return BudgetResponse.builder()
                .categoryId(categoryId)
                .category(category)
                .monthlyLimit(MoneyUtils.money(request.getMonthlyLimit()))
                .alertThresholdPercent(request.getAlertThresholdPercent())
                .build();
    }

    @Audited(value = "budget.delete", resourceId = "categoryId")
    @Transactional
    @Override
    public void delete(long categoryId) {
        int deleted = budgetRepository.deleteByUserIdAndCategoryId(currentUserService.getCurrentUserId(), categoryId);
        if (deleted == 0) throw new ResourceNotFoundException("Budget not found");
    }

    @Transactional(readOnly = true)
    @Override
    public List<BudgetStatus> status(YearMonth month) {
        long userId = currentUserService.getCurrentUserId();
        return status(userId, month != null ? month : spendingAnalyticsService.anchorMonth(userId), LocalDate.now());
    }

    @Override
    public List<BudgetStatus> status(long userId, YearMonth month, LocalDate today) {
        Map<Long, BigDecimal> spendByCategory = new LinkedHashMap<>();
        for (CategorySpend c : spendingAnalyticsService.categorySpend(userId, month.atDay(1), month.atEndOfMonth())) {
            spendByCategory.put(c.categoryId(), c.amount());
        }
        int daysInMonth = month.lengthOfMonth();
        int elapsed;
        if (YearMonth.from(today).equals(month)) elapsed = today.getDayOfMonth();
        else if (YearMonth.from(today).isAfter(month)) elapsed = daysInMonth;
        else elapsed = 0;
        List<BudgetStatus> statuses = new ArrayList<>();
        for (BudgetResponse budget : list(userId)) {
            BigDecimal categorySpend = spendByCategory.get(budget.categoryId());
            BigDecimal spent = MoneyUtils.money(categorySpend != null ? categorySpend : BigDecimal.ZERO);
            BigDecimal projected = elapsed >= 1 && elapsed < daysInMonth
                    ? spent.multiply(BigDecimal.valueOf(daysInMonth))
                            .divide(BigDecimal.valueOf(elapsed), 2, RoundingMode.HALF_UP)
                    : spent;
            BigDecimal percent = MoneyUtils.percentOf(spent, budget.monthlyLimit());
            BudgetState state;
            if (spent.compareTo(budget.monthlyLimit()) > 0) {
                state = BudgetState.EXCEEDED;
            } else if (percent.compareTo(BigDecimal.valueOf(budget.alertThresholdPercent())) >= 0
                    || projected.compareTo(budget.monthlyLimit()) > 0) {
                state = BudgetState.WARNING;
            } else {
                state = BudgetState.ON_TRACK;
            }
            statuses.add(BudgetStatus.builder()
                    .categoryId(budget.categoryId())
                    .category(budget.category())
                    .month(month)
                    .monthlyLimit(budget.monthlyLimit())
                    .spent(spent)
                    .remaining(MoneyUtils.money(budget.monthlyLimit().subtract(spent)))
                    .percentUsed(percent)
                    .projectedSpend(projected)
                    .status(state)
                    .build());
        }
        return statuses;
    }
}
