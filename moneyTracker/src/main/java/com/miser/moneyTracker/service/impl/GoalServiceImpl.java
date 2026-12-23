package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.audit.Audited;
import com.miser.moneyTracker.dto.request.ContributionRequest;
import com.miser.moneyTracker.dto.request.CreateGoalRequest;
import com.miser.moneyTracker.dto.request.UpdateGoalRequest;
import com.miser.moneyTracker.dto.response.GoalResponse;
import com.miser.moneyTracker.exception.ResourceNotFoundException;
import com.miser.moneyTracker.model.GoalRow;
import com.miser.moneyTracker.model.enums.GoalStatus;
import com.miser.moneyTracker.repository.GoalRepository;
import com.miser.moneyTracker.rules.GoalProjection;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.GoalService;
import com.miser.moneyTracker.service.SpendingAnalyticsService;
import com.miser.moneyTracker.util.MoneyUtils;
import com.miser.moneyTracker.util.TextUtils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GoalServiceImpl implements GoalService {

    private final GoalRepository goalRepository;
    private final SpendingAnalyticsService spendingAnalyticsService;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    @Override
    public List<GoalResponse> list() {
        long userId = currentUserService.getCurrentUserId();
        return describe(rows(userId), spendingAnalyticsService.baseline(userId).avgSavings(), LocalDate.now());
    }

    @Override
    public List<GoalRow> rows(long userId) {
        return goalRepository.findAllByUserId(userId);
    }

    @Override
    public List<GoalResponse> describe(List<GoalRow> goals, BigDecimal monthlySavings, LocalDate today) {
        YearMonth start = YearMonth.from(today);
        Map<Long, YearMonth> projections = GoalProjection.project(goals, monthlySavings, start);
        List<GoalResponse> described = new ArrayList<>();
        for (GoalRow g : goals) {
            BigDecimal remaining = MoneyUtils.money(g.target().subtract(g.saved()).max(BigDecimal.ZERO));
            BigDecimal required = null;
            if (g.targetDate() != null && g.status() == GoalStatus.ACTIVE) {
                long months = Math.max(ChronoUnit.MONTHS.between(start, YearMonth.from(g.targetDate())), 1);
                required = remaining.divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
            }
            YearMonth projected = projections.get(g.id());
            Boolean onTrack = g.targetDate() == null || g.status() != GoalStatus.ACTIVE
                    ? null
                    : projected != null && !projected.isAfter(YearMonth.from(g.targetDate()));
            described.add(GoalResponse.builder()
                    .id(g.id())
                    .name(g.name())
                    .targetAmount(MoneyUtils.money(g.target()))
                    .savedAmount(MoneyUtils.money(g.saved()))
                    .remaining(remaining)
                    .percentComplete(MoneyUtils.percentOf(g.saved(), g.target()))
                    .targetDate(g.targetDate())
                    .priority(g.priority())
                    .status(g.status())
                    .requiredMonthly(required)
                    .projectedCompletion(projected)
                    .onTrack(onTrack)
                    .build());
        }
        return described;
    }

    @Audited("goal.create")
    @Transactional
    @Override
    public GoalResponse create(CreateGoalRequest request) {
        long userId = currentUserService.getCurrentUserId();
        long id = goalRepository.insert(userId, TextUtils.trim(request.getName()),
                MoneyUtils.money(request.getTargetAmount()), MoneyUtils.money(request.getSavedAmount()),
                request.getTargetDate(), request.getPriority());
        return get(userId, id);
    }

    @Audited("goal.update")
    @Transactional
    @Override
    public GoalResponse update(long id, UpdateGoalRequest request) {
        long userId = currentUserService.getCurrentUserId();
        GoalRow current = find(userId, id);
        if (request.isClearTargetDate() && request.getTargetDate() != null) {
            throw new IllegalArgumentException("Send either targetDate or clearTargetDate, not both");
        }
        LocalDate targetDate = request.isClearTargetDate() ? null
                : request.getTargetDate() != null ? request.getTargetDate() : current.targetDate();
        goalRepository.update(id, userId,
                request.getName() != null ? TextUtils.trim(request.getName()) : current.name(),
                MoneyUtils.money(request.getTargetAmount() != null ? request.getTargetAmount() : current.target()),
                targetDate,
                request.getPriority() != null ? request.getPriority() : current.priority(),
                (request.getStatus() != null ? request.getStatus() : current.status()).name());
        return get(userId, id);
    }

    @Audited("goal.contribute")
    @Transactional
    @Override
    public GoalResponse contribute(long id, ContributionRequest request) {
        long userId = currentUserService.getCurrentUserId();
        GoalRow goal = find(userId, id);
        if (request.getAmount().signum() == 0) throw new IllegalArgumentException("amount must not be zero");
        BigDecimal saved = MoneyUtils.money(goal.saved().add(request.getAmount()));
        if (saved.signum() < 0) throw new IllegalArgumentException("Withdrawal exceeds saved amount");
        goalRepository.insertContribution(id, MoneyUtils.money(request.getAmount()), request.getNote());
        GoalStatus status;
        if (saved.compareTo(goal.target()) >= 0) status = GoalStatus.ACHIEVED;
        else if (goal.status() == GoalStatus.ACHIEVED) status = GoalStatus.ACTIVE;
        else status = goal.status();
        goalRepository.updateSaved(id, saved, status.name());
        return get(userId, id);
    }

    @Audited("goal.delete")
    @Transactional
    @Override
    public void delete(long id) {
        int deleted = goalRepository.deleteByIdAndUserId(id, currentUserService.getCurrentUserId());
        if (deleted == 0) throw new ResourceNotFoundException("Goal not found");
    }

    private GoalRow find(long userId, long id) {
        return rows(userId).stream().filter(g -> g.id() == id).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found"));
    }

    private GoalResponse get(long userId, long id) {
        return describe(rows(userId), spendingAnalyticsService.baseline(userId).avgSavings(), LocalDate.now())
                .stream().filter(g -> g.id() == id).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found"));
    }
}
