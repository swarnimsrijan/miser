package com.miser.moneyTracker.suggestion.rules;

import com.miser.moneyTracker.dto.response.BudgetStatus;
import com.miser.moneyTracker.dto.response.Evidence;
import com.miser.moneyTracker.dto.response.Suggestion;
import com.miser.moneyTracker.model.SuggestionContext;
import com.miser.moneyTracker.model.enums.BudgetState;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import static com.miser.moneyTracker.suggestion.rules.SuggestionFormat.confidence;
import static com.miser.moneyTracker.suggestion.rules.SuggestionFormat.rupees;

/** A budget the current month is on course to exceed. Saving: the projected overrun. */
public class BudgetPaceRule implements SuggestionRule {

    private static final String ID = "budget_pace";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public List<Suggestion> evaluate(SuggestionContext ctx) {
        List<Suggestion> result = new ArrayList<>();
        for (BudgetStatus b : ctx.budgets()) {
            if (!(b.month().equals(YearMonth.from(ctx.today())) && b.status() != BudgetState.ON_TRACK
                    && b.projectedSpend().compareTo(b.monthlyLimit()) > 0)) {
                continue;
            }
            BigDecimal over = b.projectedSpend().subtract(b.monthlyLimit());
            int daysLeft = ctx.today().lengthOfMonth() - ctx.today().getDayOfMonth() + 1;
            result.add(Suggestion.builder()
                    .key(ID + ":" + b.categoryId() + ":" + b.month())
                    .rule(ID)
                    .title(b.category() + " will pass its budget")
                    .message("At this pace " + b.category() + " ends the month at " + rupees(b.projectedSpend()) + ", "
                            + rupees(over) + " over your " + rupees(b.monthlyLimit()) + " budget. Keep the remaining "
                            + daysLeft + " days " + "under " + rupees(b.remaining().max(BigDecimal.ZERO)) + " in total.")
                    .estimatedMonthlySaving(over.setScale(2, RoundingMode.HALF_UP))
                    .confidence(confidence(0.8))
                    .evidence(List.of(
                            new Evidence("Spent so far", rupees(b.spent())),
                            new Evidence("Budget", rupees(b.monthlyLimit())),
                            new Evidence("Projected", rupees(b.projectedSpend()))))
                    .build());
        }
        return result;
    }
}
