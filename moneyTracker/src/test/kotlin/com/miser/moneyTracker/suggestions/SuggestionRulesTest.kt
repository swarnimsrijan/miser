package com.miser.moneyTracker.suggestions

import com.miser.moneyTracker.dto.response.BudgetStatus
import com.miser.moneyTracker.dto.response.GoalResponse
import com.miser.moneyTracker.dto.response.MonthlySeries
import com.miser.moneyTracker.dto.response.RecurringPayment
import com.miser.moneyTracker.dto.response.SpendingHistory
import com.miser.moneyTracker.dto.response.Suggestion
import com.miser.moneyTracker.model.SuggestionContext
import com.miser.moneyTracker.model.enums.BudgetState
import com.miser.moneyTracker.model.enums.Frequency
import com.miser.moneyTracker.model.enums.GoalStatus
import com.miser.moneyTracker.suggestion.rules.BudgetPaceRule
import com.miser.moneyTracker.suggestion.rules.CategoryOverspendRule
import com.miser.moneyTracker.suggestion.rules.DeliveryShiftRule
import com.miser.moneyTracker.suggestion.rules.GoalGapRule
import com.miser.moneyTracker.suggestion.rules.SubscriptionReviewRule
import com.miser.moneyTracker.suggestion.rules.SuggestionEngine
import com.miser.moneyTracker.suggestion.rules.SuggestionFormat.slug
import com.miser.moneyTracker.suggestion.rules.SuggestionRule
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SuggestionRulesTest {

    private val today = LocalDate.of(2026, 12, 10)
    private val months = (0 until 12).map { YearMonth.of(2025, 12).plusMonths(it.toLong()) } // Dec 2025 .. Nov 2026, complete

    private fun series(label: String, id: Long?, values: List<Double>) =
        MonthlySeries(if (id == null) "category:uncategorized" else "category:$id", label, id, months, values)

    private fun ctx(
        categories: List<MonthlySeries> = emptyList(),
        recurring: List<RecurringPayment> = emptyList(),
        budgets: List<BudgetStatus> = emptyList(),
        goals: List<GoalResponse> = emptyList(),
        delivery: Map<YearMonth, Double> = emptyMap(),
        lastPartial: Boolean = false,
    ) = SuggestionContext(
        today,
        SpendingHistory(months.first(), months.last(), lastPartial,
            series("Income", null, List(12) { 100_000.0 }).copy(key = "income"),
            series("Spending", null, List(12) { 50_000.0 }).copy(key = "expense"),
            categories),
        recurring, budgets, goals, delivery,
    )

    // Java records have no copy(); these keep the data-class style below.
    private fun MonthlySeries.copy(key: String = this.key, label: String = this.label, categoryId: Long? = this.categoryId,
                                   months: List<YearMonth> = this.months, values: List<Double> = this.values) =
        MonthlySeries(key, label, categoryId, months, values)

    private fun SpendingHistory.copy(from: YearMonth = this.from, to: YearMonth = this.to,
                                     lastMonthPartial: Boolean = this.lastMonthPartial, income: MonthlySeries = this.income,
                                     expense: MonthlySeries = this.expense, categories: List<MonthlySeries> = this.categories) =
        SpendingHistory(from, to, lastMonthPartial, income, expense, categories)

    private fun SuggestionContext.copy(history: SpendingHistory = this.history) =
        SuggestionContext(today, history, recurring, budgets, goals, deliveryByMonth)

    private fun sub(name: String, monthly: Double, category: String? = "Entertainment", active: Boolean = true,
                    frequency: Frequency = Frequency.MONTHLY) =
        RecurringPayment(name, category, frequency, BigDecimal.valueOf(monthly), BigDecimal.valueOf(monthly), 6,
            LocalDate.of(2026, 11, 3), LocalDate.of(2026, 12, 3), active)

    @Test
    fun `overspend compares the last 3 months with the median of the 6 before`() {
        val dining = series("Food", 1, List(9) { if (it < 3) 99_999.0 else 4_000.0 + it } + listOf(6_000.0, 6_500.0, 7_000.0))
        val steady = series("Bills", 3, List(12) { 30_000.0 })
        val s = CategoryOverspendRule().evaluate(ctx(listOf(dining, steady))).single()
        // Months 3..8 are 4003..4008 → median 4005.5; recent average 6500.
        assertEquals("category_overspend:category-1", s.key)
        assertEquals(BigDecimal("2494.50"), s.estimatedMonthlySaving)
        assertTrue(s.title.startsWith("Food is up 62%"), s.title)
        assertEquals(2, s.evidence.size, "no seasonal row with under 15 months")
    }

    @Test
    fun `overspend uses the same months last year so a yearly festive spike isn't flagged`() {
        // 15 months: Sep-Nov spike in both years, ordinary months in between.
        val m15 = (0 until 15).map { YearMonth.of(2025, 9).plusMonths(it.toLong()) } // Sep 2025 .. Nov 2026
        fun spike(i: Int) = m15[i].monthValue in 9..11
        fun ctx15(values: List<Double>) = ctx().let { c ->
            val income = c.history.income.copy(months = m15, values = List(15) { 1.0 })
            c.copy(history = c.history.copy(from = m15.first(), to = m15.last(), income = income,
                categories = listOf(MonthlySeries("category:2", "Shopping", 2, m15, values))))
        }
        val yearly = (0 until 15).map { if (spike(it)) 20_000.0 else 4_000.0 }
        assertTrue(CategoryOverspendRule().evaluate(ctx15(yearly)).isEmpty(), "same spike as last year")

        // This year's spike is much bigger than last year's: still flagged, against last year's level.
        val bigger = (0 until 15).map { if (spike(it)) (if (it >= 12) 40_000.0 else 20_000.0) else 4_000.0 }
        val s = CategoryOverspendRule().evaluate(ctx15(bigger)).single()
        assertEquals(BigDecimal("20000.00"), s.estimatedMonthlySaving)
        assertTrue(s.evidence.any { it.label.startsWith("Same months last year") })
    }

    @Test
    fun `overspend ignores small rises, investments and short histories`() {
        val small = series("Shopping", 2, List(9) { 1_000.0 } + List(3) { 1_400.0 }) // +40% but only ₹400
        val sip = series("Investment", 4, List(9) { 5_000.0 } + List(3) { 10_000.0 })
        assertTrue(CategoryOverspendRule().evaluate(ctx(listOf(small, sip))).isEmpty())
        // A sustained rise fires; with fewer than 9 complete months the rule stays quiet.
        val short = series("Food", 1, List(12) { if (it >= 9) 9_000.0 else 4_000.0 })
        assertEquals(1, CategoryOverspendRule().evaluate(ctx(listOf(short))).size)
        val shortHistory = ctx(listOf(short)).let { c ->
            c.copy(history = c.history.copy(income = c.history.income.copy(months = months.take(8), values = List(8) { 1.0 })))
        }
        assertTrue(CategoryOverspendRule().evaluate(shortHistory).isEmpty())
    }

    @Test
    fun `subscriptions to review are active, discretionary and not tiny`() {
        val result = SubscriptionReviewRule().evaluate(ctx(recurring = listOf(
            sub("NETFLIX", 649.0),
            sub("HOUSE RENT", 32_000.0, category = "Bills"),
            sub("OLD GYM", 1_500.0, active = false),
            sub("CLOUD STORAGE", 59.0),
            sub("ANNUAL PRIME", 125.0, frequency = Frequency.YEARLY),
            sub("BIGBASKET", 10_163.0, category = "Food", frequency = Frequency.WEEKLY),
            sub("WEEKLY CAB", 2_000.0, category = "Travel", frequency = Frequency.WEEKLY),
        )))
        assertEquals(listOf("subscription_review:netflix"), result.map { it.key })
        assertEquals(BigDecimal("649.00"), result[0].estimatedMonthlySaving)
    }

    @Test
    fun `delivery shift needs at least 2000 a month and saves 30 percent`() {
        val high = months.takeLast(3).associateWith { 5_000.0 }
        val s = DeliveryShiftRule().evaluate(ctx(delivery = high)).single()
        assertEquals(BigDecimal("1500.00"), s.estimatedMonthlySaving)
        assertTrue(DeliveryShiftRule().evaluate(ctx(delivery = months.takeLast(3).associateWith { 1_500.0 })).isEmpty())
    }

    @Test
    fun `budget pace only fires for this month's projected overrun`() {
        fun budget(month: YearMonth, state: BudgetState, projected: Int) = BudgetStatus(7, "Food", month,
            BigDecimal.valueOf(10_000), BigDecimal.valueOf(6_000), BigDecimal.valueOf(4_000), BigDecimal.valueOf(60),
            BigDecimal.valueOf(projected.toLong()), state)
        val s = BudgetPaceRule().evaluate(ctx(budgets = listOf(
            budget(YearMonth.from(today), BudgetState.WARNING, 18_000),
            budget(YearMonth.from(today).minusMonths(1), BudgetState.EXCEEDED, 15_000),
        ))).single()
        assertEquals("budget_pace:7:2026-12", s.key)
        assertEquals(BigDecimal("8000.00"), s.estimatedMonthlySaving)
        assertTrue(s.message.contains("22 days"), s.message)
    }

    @Test
    fun `goal gap lists off-track goals with the monthly amount they need`() {
        fun goal(id: Long, onTrack: Boolean?) = GoalResponse(id, "Trip", BigDecimal.valueOf(100_000), BigDecimal.valueOf(10_000),
            BigDecimal.valueOf(90_000), BigDecimal.TEN, LocalDate.of(2027, 6, 1), 1, GoalStatus.ACTIVE,
            BigDecimal.valueOf(15_000), YearMonth.of(2028, 1), onTrack)
        val s = GoalGapRule().evaluate(ctx(goals = listOf(goal(1, false), goal(2, true), goal(3, null)))).single()
        assertEquals("goal_gap:1", s.key)
        assertEquals(BigDecimal("15000.00"), s.estimatedMonthlySaving)
    }

    @Test
    fun `engine ranks by saving times confidence and survives a broken rule`() {
        val broken = object : SuggestionRule {
            override fun id() = "broken"
            override fun evaluate(ctx: SuggestionContext): List<Suggestion> = error("boom")
        }
        val engine = SuggestionEngine(listOf(broken, SubscriptionReviewRule(), DeliveryShiftRule()))
        val result = engine.run(ctx(
            recurring = listOf(sub("NETFLIX", 649.0), sub("SPOTIFY", 119.0)),
            delivery = months.takeLast(3).associateWith { 5_000.0 },
        ))
        // 1500 × 0.5 = 750 > 649 × 0.3 = 194.7 > 119 × 0.3
        assertEquals(listOf("delivery_to_groceries", "subscription_review:netflix", "subscription_review:spotify"),
            result.suggestions.map { it.key })
        assertEquals(setOf("broken"), result.failures.keys)
        assertEquals(2, engine.run(ctx(recurring = listOf(sub("A", 500.0), sub("B", 600.0), sub("C", 700.0))), 2).suggestions.size)
    }

    @Test
    fun `keys are url-safe slugs`() {
        assertEquals("swiggy-one-membership", slug("SWIGGY ONE / Membership!"))
        assertEquals("x", slug("***"))
    }
}
