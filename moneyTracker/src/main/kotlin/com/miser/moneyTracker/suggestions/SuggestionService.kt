package com.miser.moneyTracker.suggestions

import com.miser.moneyTracker.budget.BudgetService
import com.miser.moneyTracker.goal.GoalService
import com.miser.moneyTracker.insights.InsightService
import com.miser.moneyTracker.insights.SpendingAnalytics
import com.miser.moneyTracker.metrics.MiserMetrics
import com.miser.moneyTracker.ml.SpendingSeriesService
import com.miser.moneyTracker.service.CurrentUserService
import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

data class FeedbackRequest(@field:NotNull val action: FeedbackAction?)

data class FeedbackResponse(val key: String, val action: FeedbackAction)

/**
 * Savings suggestions: builds the context once, runs the rules, hides what the
 * user dismissed or did in the last [HIDE_DAYS] days, and stores feedback.
 */
@Service
class SuggestionService(
    private val jdbc: JdbcClient,
    private val series: SpendingSeriesService,
    private val analytics: SpendingAnalytics,
    private val insights: InsightService,
    private val budgets: BudgetService,
    private val goals: GoalService,
    private val metrics: MiserMetrics,
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val engine = SuggestionEngine()

    @Transactional(readOnly = true)
    fun suggestions(userId: Long, today: LocalDate = LocalDate.now()): List<Suggestion> {
        val feedback = feedback(userId)
        val cutoff = today.atStartOfDay().minusDays(HIDE_DAYS)
        val visible = generate(userId, today).mapNotNull { s ->
            val f = feedback[s.key]
            when {
                f == null -> s
                f.first == FeedbackAction.ACCEPTED -> s.copy(status = FeedbackAction.ACCEPTED)
                f.second.isAfter(cutoff) -> null
                else -> s
            }
        }
        visible.forEach { metrics.suggestionGenerated(it.rule, it.estimatedMonthlySaving.toDouble()) }
        log.info("Suggestions: {} shown, rules {}", visible.size, visible.groupingBy { it.rule }.eachCount().toSortedMap())
        return visible
    }

    @Transactional
    fun recordFeedback(userId: Long, key: String, action: FeedbackAction, today: LocalDate = LocalDate.now()): FeedbackResponse {
        // Only suggestions the user can currently get: keeps junk keys out and gives us the rule.
        val suggestion = generate(userId, today).firstOrNull { it.key == key }
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "No such suggestion")
        jdbc.sql(
            """
            insert into suggestion_feedback (user_id, suggestion_key, rule, action, updated_at)
            values (:u, :k, :r, :a, now())
            on conflict (user_id, suggestion_key) do update set action = excluded.action, updated_at = now()
            """
        ).param("u", userId).param("k", key).param("r", suggestion.rule).param("a", action.name).update()
        metrics.suggestionFeedback(suggestion.rule, action.name.lowercase())
        return FeedbackResponse(key, action)
    }

    private fun generate(userId: Long, today: LocalDate): List<Suggestion> {
        // Two years, so overspend can compare with the same months last year.
        val history = series.history(userId, HISTORY_MONTHS, today)
        val baseline = analytics.baseline(userId)
        val month = YearMonth.from(today)
        val ctx = SuggestionContext(
            today = today,
            history = history,
            recurring = insights.recurring(userId),
            budgets = if (history.to == month) budgets.status(userId, month, today) else emptyList(),
            goals = goals.describe(goals.rows(userId), baseline.avgSavings, today),
            deliveryByMonth = delivery(userId, history.from, history.to),
        )
        val result = engine.run(ctx)
        result.failures.forEach { (rule, e) ->
            metrics.suggestionRuleFailed(rule)
            log.error("Suggestion rule {} failed", rule, e)
        }
        return result.suggestions
    }

    private fun delivery(userId: Long, from: YearMonth, to: YearMonth): Map<YearMonth, Double> =
        jdbc.sql(
            """
            select date_trunc('month', t.transaction_date)::date as m, sum(t.amount) as amount
            from transactions t join sub_categories sc on sc.id = t.sub_category_id
            where t.user_id = :u and sc.name = 'Delivery' and t.transaction_type = 'DEBIT' and not t.is_transfer
              and t.transaction_date between :from and :to
            group by 1
            """
        ).param("u", userId).param("from", from.atDay(1)).param("to", to.atEndOfMonth())
            .query { rs, _ -> YearMonth.from(rs.getObject("m", LocalDate::class.java)) to rs.getBigDecimal("amount").toDouble() }
            .list().toMap()

    private fun feedback(userId: Long): Map<String, Pair<FeedbackAction, LocalDateTime>> =
        jdbc.sql("select suggestion_key, action, updated_at from suggestion_feedback where user_id = :u")
            .param("u", userId)
            .query { rs, _ ->
                rs.getString("suggestion_key") to
                    (FeedbackAction.valueOf(rs.getString("action")) to rs.getObject("updated_at", LocalDateTime::class.java))
            }.list().toMap()

    companion object {
        const val HISTORY_MONTHS = 24

        /** Dismissed or done suggestions come back after this long if they still apply. */
        const val HIDE_DAYS = 90L
    }
}

@RestController
@RequestMapping("/api/suggestions")
class SuggestionController(
    private val service: SuggestionService,
    private val currentUser: CurrentUserService,
) {
    /**
     * Ranked ways to spend less (by estimated ₹/month × confidence), each with
     * its evidence. Dismissed and done ones are hidden for 90 days.
     */
    @Operation(operationId = "listSuggestions") // explicit, so other controllers' generated ids don't shift
    @GetMapping
    fun list(): List<Suggestion> = service.suggestions(currentUser.getCurrentUserId())

    /** Accept, dismiss or mark a suggestion done. 404 if it isn't one of the user's current suggestions. */
    @Operation(operationId = "suggestionFeedback")
    @PostMapping("/{key}/feedback")
    fun feedback(@PathVariable key: String, @Valid @RequestBody request: FeedbackRequest): FeedbackResponse {
        if (key.length > 160) throw ResponseStatusException(HttpStatus.NOT_FOUND, "No such suggestion")
        return service.recordFeedback(currentUser.getCurrentUserId(), key, request.action!!)
    }
}
