package com.miser.moneyTracker.suggestion.rules;

import com.miser.moneyTracker.dto.response.Evidence;
import com.miser.moneyTracker.dto.response.Suggestion;
import com.miser.moneyTracker.model.SuggestionContext;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import static com.miser.moneyTracker.suggestion.rules.SuggestionFormat.confidence;
import static com.miser.moneyTracker.suggestion.rules.SuggestionFormat.money;
import static com.miser.moneyTracker.suggestion.rules.SuggestionFormat.rupees;

/**
 * Food delivery of at least ₹2,000 a month: cooking half of those meals at
 * home costs roughly 40% as much, so the saving is 30% of delivery spend.
 */
public class DeliveryShiftRule implements SuggestionRule {

    private static final String ID = "delivery_to_groceries";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public List<Suggestion> evaluate(SuggestionContext ctx) {
        List<Integer> idx = ctx.lastComplete(3);
        if (idx.size() < 3) return List.of();
        List<YearMonth> months = new ArrayList<>();
        for (int i : idx) months.add(ctx.history().income().months().get(i));
        double sum = 0.0;
        for (YearMonth month : months) {
            Double spend = ctx.deliveryByMonth().get(month);
            sum += spend != null ? spend : 0.0;
        }
        double avg = sum / months.size();
        if (avg < 2_000) return List.of();
        double saving = avg * 0.5 * 0.6;
        return List.of(Suggestion.builder()
                .key(ID)
                .rule(ID)
                .title("Cook some delivery meals at home")
                .message("Food delivery averaged " + rupees(avg) + " a month. Cooking half of those meals with groceries "
                        + "would save about " + rupees(saving) + " a month.")
                .estimatedMonthlySaving(money(saving))
                .confidence(confidence(0.5))
                .evidence(List.of(
                        new Evidence("Delivery, " + months.get(0) + " to " + months.get(months.size() - 1),
                                rupees(avg) + " / month"),
                        new Evidence("Assumption", "home-cooked meal ≈ 40% of the delivered price")))
                .build());
    }
}
