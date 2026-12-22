package com.miser.moneyTracker.suggestion.rules;

import com.miser.moneyTracker.dto.response.Evidence;
import com.miser.moneyTracker.dto.response.MonthlySeries;
import com.miser.moneyTracker.dto.response.Suggestion;
import com.miser.moneyTracker.model.SuggestionContext;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.miser.moneyTracker.suggestion.rules.SuggestionFormat.confidence;
import static com.miser.moneyTracker.suggestion.rules.SuggestionFormat.money;
import static com.miser.moneyTracker.suggestion.rules.SuggestionFormat.rupees;
import static com.miser.moneyTracker.suggestion.rules.SuggestionFormat.slug;

/**
 * A category whose last 3 complete months average at least 20% (and ₹500) above
 * its usual level. Usual = the median of the 6 months before, or, with a year of
 * history, the same 3 months last year if that's higher (so a festive season or
 * an annual fee that happens every year isn't reported as overspending).
 * Saving: back down to the usual level.
 */
public class CategoryOverspendRule implements SuggestionRule {

    private static final String ID = "category_overspend";
    private static final Set<String> SKIP = Set.of("Investment", "Salary", "Transfer");

    @Override
    public String id() {
        return ID;
    }

    @Override
    public List<Suggestion> evaluate(SuggestionContext ctx) {
        List<Integer> idx = ctx.lastComplete(9);
        if (idx.size() < 9) return List.of();
        List<Integer> before = idx.subList(0, 6);
        List<Integer> recent = idx.subList(idx.size() - 3, idx.size());
        List<Integer> lastYear = new ArrayList<>();
        for (int i : recent) lastYear.add(i - 12);
        if (lastYear.get(0) < 0) lastYear = null;
        List<YearMonth> months = ctx.history().income().months();
        List<Suggestion> result = new ArrayList<>();
        for (MonthlySeries c : ctx.history().categories()) {
            if (SKIP.contains(c.label())) continue;
            List<Double> beforeValues = values(c, before);
            beforeValues.sort(null);
            double median = (beforeValues.get(2) + beforeValues.get(3)) / 2;
            Double seasonal = lastYear == null ? null : average(values(c, lastYear));
            double baseline = Math.max(median, seasonal != null ? seasonal : 0.0);
            double now = average(values(c, recent));
            double extra = now - baseline;
            if (baseline <= 0 || now < baseline * 1.2 || extra < 500) continue;
            List<Evidence> evidence = new ArrayList<>();
            evidence.add(new Evidence("Last 3 months (" + months.get(recent.get(0)) + " to "
                    + months.get(recent.get(recent.size() - 1)) + ")", rupees(now) + " / month"));
            evidence.add(new Evidence("Median, " + months.get(before.get(0)) + " to "
                    + months.get(before.get(before.size() - 1)), rupees(median) + " / month"));
            if (seasonal != null) {
                evidence.add(new Evidence("Same months last year (" + months.get(lastYear.get(0)) + " to "
                        + months.get(lastYear.get(lastYear.size() - 1)) + ")", rupees(seasonal) + " / month"));
            }
            result.add(Suggestion.builder()
                    .key(ID + ":" + slug(c.key()))
                    .rule(ID)
                    .title(c.label() + " is up " + Math.round(extra / baseline * 100) + "%")
                    .message(c.label() + " averaged " + rupees(now) + " a month over the last 3 months, against a usual "
                            + rupees(baseline) + ". Getting back to your usual level saves about " + rupees(extra)
                            + " a month.")
                    .estimatedMonthlySaving(money(extra))
                    .confidence(confidence(0.6))
                    .evidence(evidence)
                    .build());
        }
        return result;
    }

    private static List<Double> values(MonthlySeries c, List<Integer> indices) {
        List<Double> values = new ArrayList<>();
        for (int i : indices) values.add(c.values().get(i));
        return values;
    }

    private static double average(List<Double> values) {
        double sum = 0.0;
        for (double v : values) sum += v;
        return values.isEmpty() ? Double.NaN : sum / values.size();
    }
}
