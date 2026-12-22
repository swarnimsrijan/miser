package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.request.ContributionRequest;
import com.miser.moneyTracker.dto.request.CreateGoalRequest;
import com.miser.moneyTracker.dto.request.UpdateGoalRequest;
import com.miser.moneyTracker.dto.response.GoalResponse;
import com.miser.moneyTracker.model.GoalRow;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Savings goals, contributions to them and their projected completion. */
public interface GoalService {

    /** The current user's goals, projected with their average monthly savings. */
    List<GoalResponse> list();

    /** The user's goals as stored. */
    List<GoalRow> rows(long userId);

    /** Goals with remaining amount, required monthly saving and projected completion. */
    List<GoalResponse> describe(List<GoalRow> goals, BigDecimal monthlySavings, LocalDate today);

    GoalResponse create(CreateGoalRequest request);

    GoalResponse update(long id, UpdateGoalRequest request);

    /** Adds to (or, with a negative amount, withdraws from) a goal. */
    GoalResponse contribute(long id, ContributionRequest request);

    void delete(long id);
}
