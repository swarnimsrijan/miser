package com.miser.moneyTracker.model;

import com.miser.moneyTracker.dto.response.BudgetStatus;
import com.miser.moneyTracker.dto.response.GoalResponse;
import com.miser.moneyTracker.dto.response.RecurringPayment;
import com.miser.moneyTracker.dto.response.SpendingHistory;

import lombok.Builder;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Everything a rule may look at. Built once per request; rules are pure functions of it. */
@Builder
public record SuggestionContext(
        LocalDate today,
        SpendingHistory history,
        List<RecurringPayment> recurring,
        /** Budgets for the current calendar month (empty if there's no data for it yet). */
        List<BudgetStatus> budgets,
        List<GoalResponse> goals,
        /** Food delivery spend (sub-category "Delivery") per month. */
        Map<YearMonth, Double> deliveryByMonth) {

    /** The last {@code n} complete months, oldest first (fewer if the history is short). */
    public List<Integer> lastComplete(int n) {
        int complete = history.completeMonths();
        List<Integer> indices = new ArrayList<>();
        for (int i = Math.max(complete - n, 0); i < complete; i++) indices.add(i);
        return indices;
    }
}
