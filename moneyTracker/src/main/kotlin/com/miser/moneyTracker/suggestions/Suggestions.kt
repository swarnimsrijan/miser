package com.miser.moneyTracker.suggestions

import com.miser.moneyTracker.budget.BudgetState
import com.miser.moneyTracker.budget.BudgetStatus
import com.miser.moneyTracker.goal.GoalResponse
import com.miser.moneyTracker.insights.Frequency
import com.miser.moneyTracker.insights.RecurringPayment
import com.miser.moneyTracker.ml.SpendingHistory
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth

/** A fact a suggestion is based on, shown to the user so they can check it. */
data class Evidence(val label: String, val value: String)

enum class FeedbackAction { ACCEPTED, DISMISSED, DONE }

data class Suggestion(
    /** Stable id: rule + subject. Used for feedback. */
    val key: String,
    val rule: String,
    val title: String,
    val message: String,
    /**
     * Rupees a month this would free up. For goal_gap it's the extra a month the
     * goal needs (money to redirect rather than a cut).
     */
    val estimatedMonthlySaving: BigDecimal,
    /** 0–1: how likely the estimate is to hold (rule-specific, see the design doc). */
    val confidence: BigDecimal,
    val evidence: List<Evidence>,
    /** The user's last feedback, if they accepted it (dismissed and done ones are hidden). */
    val status: FeedbackAction? = null,
)

/** Everything a rule may look at. Built once per request; rules are pure functions of it. */
data class SuggestionContext(
    val today: LocalDate,
    val history: SpendingHistory,
    val recurring: List<RecurringPayment>,
    /** Budgets for the current calendar month (empty if there's no data for it yet). */
    val budgets: List<BudgetStatus>,
    val goals: List<GoalResponse>,
    /** Food delivery spend (sub-category "Delivery") per month. */
    val deliveryByMonth: Map<YearMonth, Double>,
) {
    /** The last [n] complete months, oldest first (fewer if the history is short). */
    fun lastComplete(n: Int): List<Int> {
        val complete = history.completeMonths()
        return ((complete - n).coerceAtLeast(0) until complete).toList()
    }
}

interface SuggestionRule {
    /** Stable id, used in keys and as a metric tag. */
    val id: String
    fun evaluate(ctx: SuggestionContext): List<Suggestion>
}

internal fun rupees(v: Double): String = "₹" + String.format("%,.0f", v)
internal fun rupees(v: BigDecimal): String = rupees(v.toDouble())
internal fun money(v: Double): BigDecimal = BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP)
internal fun confidence(v: Double): BigDecimal = BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP)
internal fun slug(s: String): String =
    s.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').take(60).ifEmpty { "x" }

/**
 * A category whose last 3 complete months average at least 20% (and ₹500) above
 * its usual level. Usual = the median of the 6 months before, or, with a year of
 * history, the same 3 months last year if that's higher (so a festive season or
 * an annual fee that happens every year isn't reported as overspending).
 * Saving: back down to the usual level.
 */
class CategoryOverspendRule : SuggestionRule {
    override val id = "category_overspend"
    private val skip = setOf("Investment", "Salary", "Transfer")

    override fun evaluate(ctx: SuggestionContext): List<Suggestion> {
        val idx = ctx.lastComplete(9)
        if (idx.size < 9) return emptyList()
        val before = idx.take(6)
        val recent = idx.takeLast(3)
        val lastYear = recent.map { it - 12 }.takeIf { it.first() >= 0 }
        val months = ctx.history.income.months
        return ctx.history.categories.filter { it.label !in skip }.mapNotNull { c ->
            val median = before.map { c.values[it] }.sorted().let { (it[2] + it[3]) / 2 }
            val seasonal = lastYear?.map { c.values[it] }?.average()
            val baseline = maxOf(median, seasonal ?: 0.0)
            val now = recent.map { c.values[it] }.average()
            val extra = now - baseline
            if (baseline <= 0 || now < baseline * 1.2 || extra < 500) return@mapNotNull null
            Suggestion(
                key = "$id:${slug(c.key)}",
                rule = id,
                title = "${c.label} is up ${Math.round(extra / baseline * 100)}%",
                message = "${c.label} averaged ${rupees(now)} a month over the last 3 months, against a usual " +
                    "${rupees(baseline)}. Getting back to your usual level saves about ${rupees(extra)} a month.",
                estimatedMonthlySaving = money(extra),
                confidence = confidence(0.6),
                evidence = listOfNotNull(
                    Evidence("Last 3 months (${months[recent.first()]} to ${months[recent.last()]})", "${rupees(now)} / month"),
                    Evidence("Median, ${months[before.first()]} to ${months[before.last()]}", "${rupees(median)} / month"),
                    seasonal?.let { Evidence("Same months last year (${months[lastYear!!.first()]} to ${months[lastYear.last()]})", "${rupees(it)} / month") },
                ),
            )
        }
    }
}

/**
 * Active subscriptions in discretionary categories. The app can't see whether
 * they're used, so confidence is low: it asks the user to review them. Weekly
 * charges (groceries, a regular cab) and Food are habits, not subscriptions, and
 * yearly ones are too rare to act on monthly.
 */
class SubscriptionReviewRule : SuggestionRule {
    override val id = "subscription_review"
    private val discretionary = setOf("Entertainment", "Shopping", "Other", "Travel", "Education")
    private val frequencies = setOf(Frequency.MONTHLY, Frequency.QUARTERLY)

    override fun evaluate(ctx: SuggestionContext): List<Suggestion> =
        ctx.recurring.filter {
            it.active && it.frequency in frequencies && (it.category == null || it.category in discretionary) &&
                it.monthlyEquivalent >= BigDecimal.valueOf(100)
        }.map { r ->
            Suggestion(
                key = "$id:${slug(r.name)}",
                rule = id,
                title = "Still using ${r.name}?",
                message = "${r.name} costs about ${rupees(r.monthlyEquivalent)} a month (${r.occurrences} charges so far). " +
                    "Cancel it if you no longer use it.",
                estimatedMonthlySaving = r.monthlyEquivalent.setScale(2, RoundingMode.HALF_UP),
                confidence = confidence(0.3),
                evidence = listOf(
                    Evidence("Charged", "${rupees(r.typicalAmount)} ${r.frequency.name.lowercase()}"),
                    Evidence("Last charge", r.lastDate.toString()),
                    Evidence("Next expected", r.nextExpectedDate.toString()),
                ),
            )
        }
}

/**
 * Food delivery of at least ₹2,000 a month: cooking half of those meals at
 * home costs roughly 40% as much, so the saving is 30% of delivery spend.
 */
class DeliveryShiftRule : SuggestionRule {
    override val id = "delivery_to_groceries"

    override fun evaluate(ctx: SuggestionContext): List<Suggestion> {
        val idx = ctx.lastComplete(3)
        if (idx.size < 3) return emptyList()
        val months = idx.map { ctx.history.income.months[it] }
        val avg = months.map { ctx.deliveryByMonth[it] ?: 0.0 }.average()
        if (avg < 2_000) return emptyList()
        val saving = avg * 0.5 * 0.6
        return listOf(Suggestion(
            key = id,
            rule = id,
            title = "Cook some delivery meals at home",
            message = "Food delivery averaged ${rupees(avg)} a month. Cooking half of those meals with groceries " +
                "would save about ${rupees(saving)} a month.",
            estimatedMonthlySaving = money(saving),
            confidence = confidence(0.5),
            evidence = listOf(
                Evidence("Delivery, ${months.first()} to ${months.last()}", "${rupees(avg)} / month"),
                Evidence("Assumption", "home-cooked meal ≈ 40% of the delivered price"),
            ),
        ))
    }
}

/** A budget the current month is on course to exceed. Saving: the projected overrun. */
class BudgetPaceRule : SuggestionRule {
    override val id = "budget_pace"

    override fun evaluate(ctx: SuggestionContext): List<Suggestion> =
        ctx.budgets.filter {
            it.month == YearMonth.from(ctx.today) && it.status != BudgetState.ON_TRACK && it.projectedSpend > it.monthlyLimit
        }.map { b ->
            val over = b.projectedSpend - b.monthlyLimit
            val daysLeft = ctx.today.lengthOfMonth() - ctx.today.dayOfMonth + 1
            Suggestion(
                key = "$id:${b.categoryId}:${b.month}",
                rule = id,
                title = "${b.category} will pass its budget",
                message = "At this pace ${b.category} ends the month at ${rupees(b.projectedSpend)}, " +
                    "${rupees(over)} over your ${rupees(b.monthlyLimit)} budget. Keep the remaining $daysLeft days " +
                    "under ${rupees(b.remaining.max(BigDecimal.ZERO))} in total.",
                estimatedMonthlySaving = over.setScale(2, RoundingMode.HALF_UP),
                confidence = confidence(0.8),
                evidence = listOf(
                    Evidence("Spent so far", rupees(b.spent)),
                    Evidence("Budget", rupees(b.monthlyLimit)),
                    Evidence("Projected", rupees(b.projectedSpend)),
                ),
            )
        }
}

/** An active goal that's off track for its date. "Saving": the monthly amount it needs. */
class GoalGapRule : SuggestionRule {
    override val id = "goal_gap"

    override fun evaluate(ctx: SuggestionContext): List<Suggestion> =
        ctx.goals.filter { it.onTrack == false && it.requiredMonthly != null && it.requiredMonthly.signum() > 0 }.map { g ->
            Suggestion(
                key = "$id:${g.id}",
                rule = id,
                title = "${g.name} needs ${rupees(g.requiredMonthly!!)} a month",
                message = "To reach ${rupees(g.targetAmount)} by ${g.targetDate}, set aside ${rupees(g.requiredMonthly)} " +
                    "a month. The other suggestions here can free some of it up.",
                estimatedMonthlySaving = g.requiredMonthly.setScale(2, RoundingMode.HALF_UP),
                confidence = confidence(0.7),
                evidence = listOf(
                    Evidence("Saved", "${rupees(g.savedAmount)} of ${rupees(g.targetAmount)}"),
                    Evidence("Projected completion", g.projectedCompletion?.toString() ?: "not at the current savings rate"),
                ),
            )
        }
}

/** Runs every rule and ranks by expected value (saving × confidence). */
class SuggestionEngine(
    val rules: List<SuggestionRule> = listOf(
        CategoryOverspendRule(), SubscriptionReviewRule(), DeliveryShiftRule(), BudgetPaceRule(), GoalGapRule(),
    ),
) {
    data class Result(val suggestions: List<Suggestion>, val failures: Map<String, Throwable>)

    fun run(ctx: SuggestionContext, limit: Int = 20): Result {
        val failures = LinkedHashMap<String, Throwable>()
        val all = rules.flatMap { rule ->
            try {
                rule.evaluate(ctx)
            } catch (e: RuntimeException) {
                failures[rule.id] = e
                emptyList()
            }
        }
        val ranked = all.distinctBy { it.key }
            .sortedByDescending { it.estimatedMonthlySaving.toDouble() * it.confidence.toDouble() }
            .take(limit)
        return Result(ranked, failures)
    }
}
