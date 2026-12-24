package com.miser.moneyTracker.suggestions;

import com.miser.moneyTracker.dto.response.BudgetStatus;
import com.miser.moneyTracker.dto.response.GoalResponse;
import com.miser.moneyTracker.dto.response.MonthlySeries;
import com.miser.moneyTracker.dto.response.RecurringPayment;
import com.miser.moneyTracker.dto.response.SpendingHistory;
import com.miser.moneyTracker.dto.response.Suggestion;
import com.miser.moneyTracker.model.SuggestionContext;
import com.miser.moneyTracker.model.enums.BudgetState;
import com.miser.moneyTracker.model.enums.Frequency;
import com.miser.moneyTracker.model.enums.GoalStatus;
import com.miser.moneyTracker.suggestion.rules.BudgetPaceRule;
import com.miser.moneyTracker.suggestion.rules.CategoryOverspendRule;
import com.miser.moneyTracker.suggestion.rules.DeliveryShiftRule;
import com.miser.moneyTracker.suggestion.rules.GoalGapRule;
import com.miser.moneyTracker.suggestion.rules.SubscriptionReviewRule;
import com.miser.moneyTracker.suggestion.rules.SuggestionEngine;
import com.miser.moneyTracker.suggestion.rules.SuggestionRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;

import static com.miser.moneyTracker.suggestion.rules.SuggestionFormat.slug;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SuggestionRulesTest {

    private final LocalDate today = LocalDate.of(2026, 12, 10);
    /** Dec 2025 .. Nov 2026, complete. */
    private final List<YearMonth> months = IntStream.range(0, 12).mapToObj(i -> YearMonth.of(2025, 12).plusMonths(i)).toList();

    private MonthlySeries series(String label, Long id, List<Double> values) {
        return new MonthlySeries(id == null ? "category:uncategorized" : "category:" + id, label, id, months, values);
    }

    /** Builds a context; every part defaults to empty, as in the original data-class style. */
    private final class Ctx {
        List<MonthlySeries> categories = List.of();
        List<RecurringPayment> recurring = List.of();
        List<BudgetStatus> budgets = List.of();
        List<GoalResponse> goals = List.of();
        Map<YearMonth, Double> delivery = Map.of();
        boolean lastPartial = false;

        Ctx categories(MonthlySeries... c) { categories = List.of(c); return this; }
        Ctx recurring(RecurringPayment... r) { recurring = List.of(r); return this; }
        Ctx budgets(BudgetStatus... b) { budgets = List.of(b); return this; }
        Ctx goals(GoalResponse... g) { goals = List.of(g); return this; }
        Ctx delivery(Map<YearMonth, Double> d) { delivery = d; return this; }

        SuggestionContext build() {
            MonthlySeries income = withKey(series("Income", null, Collections.nCopies(12, 100_000.0)), "income");
            MonthlySeries expense = withKey(series("Spending", null, Collections.nCopies(12, 50_000.0)), "expense");
            return new SuggestionContext(today,
                    new SpendingHistory(months.getFirst(), months.getLast(), lastPartial, income, expense, categories),
                    recurring, budgets, goals, delivery);
        }
    }

    private Ctx ctx() {
        return new Ctx();
    }

    // Java records have no copy(); these stand in for the few copies the tests make.
    private static MonthlySeries withKey(MonthlySeries s, String key) {
        return new MonthlySeries(key, s.label(), s.categoryId(), s.months(), s.values());
    }

    private static MonthlySeries withData(MonthlySeries s, List<YearMonth> months, List<Double> values) {
        return new MonthlySeries(s.key(), s.label(), s.categoryId(), months, values);
    }

    private SuggestionContext withHistory(SuggestionContext c, SpendingHistory history) {
        return new SuggestionContext(today, history, c.recurring(), c.budgets(), c.goals(), c.deliveryByMonth());
    }

    private static RecurringPayment sub(String name, double monthly) {
        return sub(name, monthly, "Entertainment", true, Frequency.MONTHLY);
    }

    private static RecurringPayment sub(String name, double monthly, String category, boolean active, Frequency frequency) {
        return new RecurringPayment(name, category, frequency, BigDecimal.valueOf(monthly), BigDecimal.valueOf(monthly), 6,
                LocalDate.of(2026, 11, 3), LocalDate.of(2026, 12, 3), active);
    }

    private Map<YearMonth, Double> lastThreeMonths(double amount) {
        Map<YearMonth, Double> m = new LinkedHashMap<>();
        for (YearMonth month : months.subList(months.size() - 3, months.size())) m.put(month, amount);
        return m;
    }

    private static List<Double> values(int n, java.util.function.IntToDoubleFunction f) {
        return IntStream.range(0, n).mapToDouble(f).boxed().toList();
    }

    private static <T> List<T> concat(List<T> a, List<T> b) {
        List<T> out = new ArrayList<>(a);
        out.addAll(b);
        return out;
    }

    private static <T> T single(List<T> list) {
        assertEquals(1, list.size(), "expected exactly one: " + list);
        return list.getFirst();
    }

    @Test
    @DisplayName("overspend compares the last 3 months with the median of the 6 before")
    void overspendComparesTheLast3MonthsWithTheMedianOfThe6Before() {
        MonthlySeries dining = series("Food", 1L, concat(values(9, i -> i < 3 ? 99_999.0 : 4_000.0 + i), List.of(6_000.0, 6_500.0, 7_000.0)));
        MonthlySeries steady = series("Bills", 3L, Collections.nCopies(12, 30_000.0));
        Suggestion s = single(new CategoryOverspendRule().evaluate(ctx().categories(dining, steady).build()));
        // Months 3..8 are 4003..4008 → median 4005.5; recent average 6500.
        assertEquals("category_overspend:category-1", s.key());
        assertEquals(new BigDecimal("2494.50"), s.estimatedMonthlySaving());
        assertTrue(s.title().startsWith("Food is up 62%"), s.title());
        assertEquals(2, s.evidence().size(), "no seasonal row with under 15 months");
    }

    @Test
    @DisplayName("overspend uses the same months last year so a yearly festive spike isn't flagged")
    void overspendUsesTheSameMonthsLastYearSoAYearlyFestiveSpikeIsNotFlagged() {
        // 15 months: Sep-Nov spike in both years, ordinary months in between.
        List<YearMonth> m15 = IntStream.range(0, 15).mapToObj(i -> YearMonth.of(2025, 9).plusMonths(i)).toList(); // Sep 2025 .. Nov 2026
        IntPredicate spike = i -> m15.get(i).getMonthValue() >= 9 && m15.get(i).getMonthValue() <= 11;
        java.util.function.Function<List<Double>, SuggestionContext> ctx15 = vals -> {
            SuggestionContext c = ctx().build();
            SpendingHistory h = c.history();
            MonthlySeries income = withData(h.income(), m15, Collections.nCopies(15, 1.0));
            return withHistory(c, new SpendingHistory(m15.getFirst(), m15.getLast(), h.lastMonthPartial(), income, h.expense(),
                    List.of(new MonthlySeries("category:2", "Shopping", 2L, m15, vals))));
        };
        List<Double> yearly = values(15, i -> spike.test(i) ? 20_000.0 : 4_000.0);
        assertTrue(new CategoryOverspendRule().evaluate(ctx15.apply(yearly)).isEmpty(), "same spike as last year");

        // This year's spike is much bigger than last year's: still flagged, against last year's level.
        List<Double> bigger = values(15, i -> spike.test(i) ? (i >= 12 ? 40_000.0 : 20_000.0) : 4_000.0);
        Suggestion s = single(new CategoryOverspendRule().evaluate(ctx15.apply(bigger)));
        assertEquals(new BigDecimal("20000.00"), s.estimatedMonthlySaving());
        assertTrue(s.evidence().stream().anyMatch(e -> e.label().startsWith("Same months last year")));
    }

    @Test
    @DisplayName("overspend ignores small rises, investments and short histories")
    void overspendIgnoresSmallRisesInvestmentsAndShortHistories() {
        MonthlySeries small = series("Shopping", 2L, concat(Collections.nCopies(9, 1_000.0), Collections.nCopies(3, 1_400.0))); // +40% but only ₹400
        MonthlySeries sip = series("Investment", 4L, concat(Collections.nCopies(9, 5_000.0), Collections.nCopies(3, 10_000.0)));
        assertTrue(new CategoryOverspendRule().evaluate(ctx().categories(small, sip).build()).isEmpty());
        // A sustained rise fires; with fewer than 9 complete months the rule stays quiet.
        MonthlySeries shortRise = series("Food", 1L, values(12, i -> i >= 9 ? 9_000.0 : 4_000.0));
        assertEquals(1, new CategoryOverspendRule().evaluate(ctx().categories(shortRise).build()).size());
        SuggestionContext c = ctx().categories(shortRise).build();
        SpendingHistory h = c.history();
        SuggestionContext shortHistory = withHistory(c, new SpendingHistory(h.from(), h.to(), h.lastMonthPartial(),
                withData(h.income(), months.subList(0, 8), Collections.nCopies(8, 1.0)), h.expense(), h.categories()));
        assertTrue(new CategoryOverspendRule().evaluate(shortHistory).isEmpty());
    }

    @Test
    @DisplayName("subscriptions to review are active, discretionary and not tiny")
    void subscriptionsToReviewAreActiveDiscretionaryAndNotTiny() {
        List<Suggestion> result = new SubscriptionReviewRule().evaluate(ctx().recurring(
                sub("NETFLIX", 649.0),
                sub("HOUSE RENT", 32_000.0, "Bills", true, Frequency.MONTHLY),
                sub("OLD GYM", 1_500.0, "Entertainment", false, Frequency.MONTHLY),
                sub("CLOUD STORAGE", 59.0),
                sub("ANNUAL PRIME", 125.0, "Entertainment", true, Frequency.YEARLY),
                sub("BIGBASKET", 10_163.0, "Food", true, Frequency.WEEKLY),
                sub("WEEKLY CAB", 2_000.0, "Travel", true, Frequency.WEEKLY)
        ).build());
        assertEquals(List.of("subscription_review:netflix"), result.stream().map(Suggestion::key).toList());
        assertEquals(new BigDecimal("649.00"), result.getFirst().estimatedMonthlySaving());
    }

    @Test
    @DisplayName("delivery shift needs at least 2000 a month and saves 30 percent")
    void deliveryShiftNeedsAtLeast2000AMonthAndSaves30Percent() {
        Suggestion s = single(new DeliveryShiftRule().evaluate(ctx().delivery(lastThreeMonths(5_000.0)).build()));
        assertEquals(new BigDecimal("1500.00"), s.estimatedMonthlySaving());
        assertTrue(new DeliveryShiftRule().evaluate(ctx().delivery(lastThreeMonths(1_500.0)).build()).isEmpty());
    }

    private static BudgetStatus budget(YearMonth month, BudgetState state, int projected) {
        return new BudgetStatus(7, "Food", month, BigDecimal.valueOf(10_000), BigDecimal.valueOf(6_000), BigDecimal.valueOf(4_000),
                BigDecimal.valueOf(60), BigDecimal.valueOf(projected), state);
    }

    @Test
    @DisplayName("budget pace only fires for this month's projected overrun")
    void budgetPaceOnlyFiresForThisMonthsProjectedOverrun() {
        Suggestion s = single(new BudgetPaceRule().evaluate(ctx().budgets(
                budget(YearMonth.from(today), BudgetState.WARNING, 18_000),
                budget(YearMonth.from(today).minusMonths(1), BudgetState.EXCEEDED, 15_000)
        ).build()));
        assertEquals("budget_pace:7:2026-12", s.key());
        assertEquals(new BigDecimal("8000.00"), s.estimatedMonthlySaving());
        assertTrue(s.message().contains("22 days"), s.message());
    }

    private static GoalResponse goal(long id, Boolean onTrack) {
        return new GoalResponse(id, "Trip", BigDecimal.valueOf(100_000), BigDecimal.valueOf(10_000), BigDecimal.valueOf(90_000),
                BigDecimal.TEN, LocalDate.of(2027, 6, 1), 1, GoalStatus.ACTIVE, BigDecimal.valueOf(15_000), YearMonth.of(2028, 1), onTrack);
    }

    @Test
    @DisplayName("goal gap lists off-track goals with the monthly amount they need")
    void goalGapListsOffTrackGoalsWithTheMonthlyAmountTheyNeed() {
        Suggestion s = single(new GoalGapRule().evaluate(ctx().goals(goal(1, false), goal(2, true), goal(3, null)).build()));
        assertEquals("goal_gap:1", s.key());
        assertEquals(new BigDecimal("15000.00"), s.estimatedMonthlySaving());
    }

    @Test
    @DisplayName("engine ranks by saving times confidence and survives a broken rule")
    void engineRanksBySavingTimesConfidenceAndSurvivesABrokenRule() {
        SuggestionRule broken = new SuggestionRule() {
            @Override public String id() { return "broken"; }
            @Override public List<Suggestion> evaluate(SuggestionContext ctx) { throw new IllegalStateException("boom"); }
        };
        SuggestionEngine engine = new SuggestionEngine(List.of(broken, new SubscriptionReviewRule(), new DeliveryShiftRule()));
        SuggestionEngine.Result result = engine.run(ctx()
                .recurring(sub("NETFLIX", 649.0), sub("SPOTIFY", 119.0))
                .delivery(lastThreeMonths(5_000.0))
                .build());
        // 1500 × 0.5 = 750 > 649 × 0.3 = 194.7 > 119 × 0.3
        assertEquals(List.of("delivery_to_groceries", "subscription_review:netflix", "subscription_review:spotify"),
                result.suggestions().stream().map(Suggestion::key).toList());
        assertEquals(Set.of("broken"), result.failures().keySet());
        assertEquals(2, engine.run(ctx().recurring(sub("A", 500.0), sub("B", 600.0), sub("C", 700.0)).build(), 2).suggestions().size());
    }

    @Test
    @DisplayName("keys are url-safe slugs")
    void keysAreUrlSafeSlugs() {
        assertEquals("swiggy-one-membership", slug("SWIGGY ONE / Membership!"));
        assertEquals("x", slug("***"));
    }
}
