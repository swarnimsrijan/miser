package com.miser.moneyTracker.suggestion.rules;

import com.miser.moneyTracker.dto.response.Evidence;
import com.miser.moneyTracker.dto.response.GoalResponse;
import com.miser.moneyTracker.dto.response.Suggestion;
import com.miser.moneyTracker.model.SuggestionContext;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import static com.miser.moneyTracker.suggestion.rules.SuggestionFormat.confidence;
import static com.miser.moneyTracker.suggestion.rules.SuggestionFormat.rupees;

/** An active goal that's off track for its date. "Saving": the monthly amount it needs. */
public class GoalGapRule implements SuggestionRule {

    private static final String ID = "goal_gap";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public List<Suggestion> evaluate(SuggestionContext ctx) {
        List<Suggestion> result = new ArrayList<>();
        for (GoalResponse g : ctx.goals()) {
            if (!(Boolean.FALSE.equals(g.onTrack()) && g.requiredMonthly() != null
                    && g.requiredMonthly().signum() > 0)) {
                continue;
            }
            result.add(Suggestion.builder()
                    .key(ID + ":" + g.id())
                    .rule(ID)
                    .title(g.name() + " needs " + rupees(g.requiredMonthly()) + " a month")
                    .message("To reach " + rupees(g.targetAmount()) + " by " + g.targetDate() + ", set aside "
                            + rupees(g.requiredMonthly()) + " " + "a month. The other suggestions here can free some of it up.")
                    .estimatedMonthlySaving(g.requiredMonthly().setScale(2, RoundingMode.HALF_UP))
                    .confidence(confidence(0.7))
                    .evidence(List.of(
                            new Evidence("Saved", rupees(g.savedAmount()) + " of " + rupees(g.targetAmount())),
                            new Evidence("Projected completion", g.projectedCompletion() != null
                                    ? g.projectedCompletion().toString() : "not at the current savings rate")))
                    .build());
        }
        return result;
    }
}
