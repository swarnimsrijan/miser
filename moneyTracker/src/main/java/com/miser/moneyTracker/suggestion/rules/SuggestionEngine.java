package com.miser.moneyTracker.suggestion.rules;

import com.miser.moneyTracker.dto.response.Suggestion;
import com.miser.moneyTracker.model.SuggestionContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Runs every rule and ranks by expected value (saving × confidence). */
public class SuggestionEngine {

    public record Result(List<Suggestion> suggestions, Map<String, Throwable> failures) {
    }

    private final List<SuggestionRule> rules;

    public SuggestionEngine() {
        this(List.of(new CategoryOverspendRule(), new SubscriptionReviewRule(), new DeliveryShiftRule(),
                new BudgetPaceRule(), new GoalGapRule()));
    }

    public SuggestionEngine(List<SuggestionRule> rules) {
        this.rules = rules;
    }

    public List<SuggestionRule> rules() {
        return rules;
    }

    public Result run(SuggestionContext ctx) {
        return run(ctx, 20);
    }

    public Result run(SuggestionContext ctx, int limit) {
        Map<String, Throwable> failures = new LinkedHashMap<>();
        List<Suggestion> all = new ArrayList<>();
        for (SuggestionRule rule : rules) {
            try {
                all.addAll(rule.evaluate(ctx));
            } catch (RuntimeException e) {
                failures.put(rule.id(), e);
            }
        }
        Set<String> seen = new HashSet<>();
        List<Suggestion> ranked = new ArrayList<>();
        for (Suggestion s : all) if (seen.add(s.key())) ranked.add(s);
        ranked.sort(Comparator.comparingDouble(
                (Suggestion s) -> s.estimatedMonthlySaving().doubleValue() * s.confidence().doubleValue()).reversed());
        return new Result(new ArrayList<>(ranked.subList(0, Math.min(limit, ranked.size()))), failures);
    }
}
