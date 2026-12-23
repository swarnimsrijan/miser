package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.audit.Audited;
import com.miser.moneyTracker.dto.response.FeedbackResponse;
import com.miser.moneyTracker.dto.response.SpendingHistory;
import com.miser.moneyTracker.dto.response.Suggestion;
import com.miser.moneyTracker.metrics.MiserMetrics;
import com.miser.moneyTracker.model.Baseline;
import com.miser.moneyTracker.model.SuggestionContext;
import com.miser.moneyTracker.model.SuggestionFeedback;
import com.miser.moneyTracker.model.enums.FeedbackAction;
import com.miser.moneyTracker.repository.SuggestionRepository;
import com.miser.moneyTracker.service.BudgetService;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.GoalService;
import com.miser.moneyTracker.service.InsightService;
import com.miser.moneyTracker.service.SpendingAnalyticsService;
import com.miser.moneyTracker.service.SpendingSeriesService;
import com.miser.moneyTracker.service.SuggestionService;
import com.miser.moneyTracker.suggestion.rules.SuggestionEngine;

import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

@Timed(value = "miser.query", description = "Service method latency (reads and reports)")
@Slf4j
@Service
@RequiredArgsConstructor
public class SuggestionServiceImpl implements SuggestionService {

    private final SuggestionRepository suggestionRepository;
    private final SpendingSeriesService spendingSeriesService;
    private final SpendingAnalyticsService spendingAnalyticsService;
    private final InsightService insightService;
    private final BudgetService budgetService;
    private final GoalService goalService;
    private final MiserMetrics metrics;
    private final CurrentUserService currentUserService;
    private final SuggestionEngine engine = new SuggestionEngine();

    @Transactional(readOnly = true)
    @Override
    public List<Suggestion> suggestions() {
        return suggestions(currentUserService.getCurrentUserId(), LocalDate.now());
    }

    @Transactional(readOnly = true)
    @Override
    public List<Suggestion> suggestions(long userId, LocalDate today) {
        Map<String, SuggestionFeedback> feedback = suggestionRepository.findFeedback(userId);
        LocalDateTime cutoff = today.atStartOfDay().minusDays(HIDE_DAYS);
        List<Suggestion> visible = new ArrayList<>();
        for (Suggestion s : generate(userId, today)) {
            SuggestionFeedback f = feedback.get(s.key());
            if (f == null) visible.add(s);
            else if (f.action() == FeedbackAction.ACCEPTED) visible.add(s.toBuilder().status(FeedbackAction.ACCEPTED).build());
            else if (f.updatedAt().isAfter(cutoff)) continue;
            else visible.add(s);
        }
        Map<String, Integer> rules = new TreeMap<>();
        for (Suggestion s : visible) {
            metrics.suggestionGenerated(s.rule(), s.estimatedMonthlySaving().doubleValue());
        }
        for (Suggestion s : visible) rules.merge(s.rule(), 1, Integer::sum);
        log.info("Suggestions: {} shown, rules {}", visible.size(), rules);
        return visible;
    }

    @Audited(value = "suggestion.feedback", resourceId = "key")
    @Transactional
    @Override
    public FeedbackResponse recordFeedback(String key, FeedbackAction action) {
        return recordFeedback(currentUserService.getCurrentUserId(), key, action, LocalDate.now());
    }

    @Transactional
    @Override
    public FeedbackResponse recordFeedback(long userId, String key, FeedbackAction action, LocalDate today) {
        // Only suggestions the user can currently get: keeps junk keys out and gives us the rule.
        Suggestion suggestion = generate(userId, today).stream().filter(s -> s.key().equals(key)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No such suggestion"));
        suggestionRepository.upsertFeedback(userId, key, suggestion.rule(), action.name());
        metrics.suggestionFeedback(suggestion.rule(), action.name().toLowerCase(Locale.ROOT));
        return new FeedbackResponse(key, action);
    }

    private List<Suggestion> generate(long userId, LocalDate today) {
        // Two years, so overspend can compare with the same months last year.
        SpendingHistory history = spendingSeriesService.history(userId, HISTORY_MONTHS, today);
        Baseline baseline = spendingAnalyticsService.baseline(userId);
        YearMonth month = YearMonth.from(today);
        SuggestionContext ctx = SuggestionContext.builder()
                .today(today)
                .history(history)
                .recurring(insightService.recurring(userId))
                .budgets(history.to().equals(month) ? budgetService.status(userId, month, today) : List.of())
                .goals(goalService.describe(goalService.rows(userId), baseline.avgSavings(), today))
                .deliveryByMonth(suggestionRepository.findDeliverySpendByMonth(userId, history.from().atDay(1),
                        history.to().atEndOfMonth()))
                .build();
        SuggestionEngine.Result result = engine.run(ctx);
        result.failures().forEach((rule, e) -> {
            metrics.suggestionRuleFailed(rule);
            log.error("Suggestion rule {} failed", rule, e);
        });
        return result.suggestions();
    }
}
