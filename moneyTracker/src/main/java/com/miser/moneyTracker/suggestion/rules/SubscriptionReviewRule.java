package com.miser.moneyTracker.suggestion.rules;

import com.miser.moneyTracker.dto.response.Evidence;
import com.miser.moneyTracker.dto.response.RecurringPayment;
import com.miser.moneyTracker.dto.response.Suggestion;
import com.miser.moneyTracker.model.SuggestionContext;
import com.miser.moneyTracker.model.enums.Frequency;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static com.miser.moneyTracker.suggestion.rules.SuggestionFormat.confidence;
import static com.miser.moneyTracker.suggestion.rules.SuggestionFormat.rupees;
import static com.miser.moneyTracker.suggestion.rules.SuggestionFormat.slug;

/**
 * Active subscriptions in discretionary categories. The app can't see whether
 * they're used, so confidence is low: it asks the user to review them. Weekly
 * charges (groceries, a regular cab) and Food are habits, not subscriptions, and
 * yearly ones are too rare to act on monthly.
 */
public class SubscriptionReviewRule implements SuggestionRule {

    private static final String ID = "subscription_review";
    private static final Set<String> DISCRETIONARY = Set.of("Entertainment", "Shopping", "Other", "Travel", "Education");
    private static final Set<Frequency> FREQUENCIES = Set.of(Frequency.MONTHLY, Frequency.QUARTERLY);

    @Override
    public String id() {
        return ID;
    }

    @Override
    public List<Suggestion> evaluate(SuggestionContext ctx) {
        List<Suggestion> result = new ArrayList<>();
        for (RecurringPayment r : ctx.recurring()) {
            if (!(r.active() && FREQUENCIES.contains(r.frequency())
                    && (r.category() == null || DISCRETIONARY.contains(r.category()))
                    && r.monthlyEquivalent().compareTo(BigDecimal.valueOf(100)) >= 0)) {
                continue;
            }
            result.add(Suggestion.builder()
                    .key(ID + ":" + slug(r.name()))
                    .rule(ID)
                    .title("Still using " + r.name() + "?")
                    .message(r.name() + " costs about " + rupees(r.monthlyEquivalent()) + " a month (" + r.occurrences()
                            + " charges so far). " + "Cancel it if you no longer use it.")
                    .estimatedMonthlySaving(r.monthlyEquivalent().setScale(2, RoundingMode.HALF_UP))
                    .confidence(confidence(0.3))
                    .evidence(List.of(
                            new Evidence("Charged", rupees(r.typicalAmount()) + " "
                                    + r.frequency().name().toLowerCase(Locale.ROOT)),
                            new Evidence("Last charge", r.lastDate().toString()),
                            new Evidence("Next expected", r.nextExpectedDate().toString())))
                    .build());
        }
        return result;
    }
}
