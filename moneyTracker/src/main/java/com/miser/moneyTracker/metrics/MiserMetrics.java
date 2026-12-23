package com.miser.moneyTracker.metrics;

import com.miser.moneyTracker.parser.StatementPasswordException;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Business metrics, exported at /actuator/prometheus on the internal
 * management port. Tags are low-cardinality on purpose (no user ids, file
 * names or amounts): issuer codes and layout ids come from fixed lists.
 */
@Component
@RequiredArgsConstructor
public class MiserMetrics {

    private static final Pattern SAFE_TAG = Pattern.compile("[A-Za-z0-9_-]{1,40}");

    private final MeterRegistry registry;

    /** A statement parsed successfully. */
    public void statementParsed(String kind, String type, String issuer, String layout, long transactions) {
        counter("miser.statements.uploaded", "result", "parsed", "kind", kind, "type", type,
                "issuer", tag(issuer), "layout", tag(layout)).increment();
        registry.summary("miser.statements.transactions", "kind", kind, "issuer", tag(issuer))
                .record((double) transactions);
    }

    /** A statement could not be parsed; {@code issuerHint} is the linked bank (the document's issuer is unknown). */
    public void statementFailed(String kind, String type, String issuerHint, Throwable error) {
        String reason = error instanceof StatementPasswordException password
                ? password.getReason().name().toLowerCase(Locale.ROOT)
                : "parse_error";
        counter("miser.statements.uploaded", "result", "failed", "kind", kind, "type", type,
                "issuer", tag(issuerHint), "layout", "none").increment();
        counter("miser.statements.parse.failures", "kind", kind, "type", type, "issuer", tag(issuerHint),
                "reason", reason).increment();
    }

    public void reconciliationPairs(int pairs) {
        if (pairs > 0) counter("miser.reconciliation.pairs").increment((double) pairs);
    }

    public void accountDeleted(String result) {
        counter("miser.accounts.deleted", "result", result).increment();
    }

    public void dataExported(boolean withFiles) {
        counter("miser.data.exports", "files", Boolean.toString(withFiles)).increment();
    }

    /** One candidate model backtested on one series; {@code outcome} is ok or failed. */
    public void forecastRun(String model, String outcome) {
        counter("miser.forecast.runs", "model", tag(model), "outcome", outcome).increment();
    }

    public void forecastBacktestError(String model, double mae, Double mape) {
        registry.summary("miser.forecast.backtest.error", "model", tag(model), "metric", "mae").record(mae);
        if (mape != null) {
            registry.summary("miser.forecast.backtest.error", "model", tag(model), "metric", "mape").record(mape);
        }
    }

    /** The model chosen for one series (including fallback_average and no_data). */
    public void forecastModelSelected(String model) {
        counter("miser.forecast.model.selected", "model", tag(model)).increment();
    }

    /** A suggestion shown to a user, with its estimated monthly saving in rupees. */
    public void suggestionGenerated(String rule, double saving) {
        counter("miser.suggestions.generated", "rule", tag(rule)).increment();
        registry.summary("miser.suggestions.estimated.saving.rupees", "rule", tag(rule)).record(saving);
    }

    /** {@code action} is accepted, dismissed or done. */
    public void suggestionFeedback(String rule, String action) {
        counter("miser.suggestions.feedback", "rule", tag(rule), "action", action).increment();
    }

    public void suggestionRuleFailed(String rule) {
        counter("miser.suggestions.rule.failures", "rule", tag(rule)).increment();
    }

    private Counter counter(String name, String... tags) {
        return registry.counter(name, tags);
    }

    /**
     * One audited action (see {@code audit.Audited}). {@code action} is a fixed
     * {@code <resource>.<verb>} name from the code; {@code outcome} is success,
     * denied, rejected, conflict or error.
     */
    public void auditEvent(String action, String outcome) {
        String safeAction = action != null && action.matches("[a-z_]{1,30}\\.[a-z_]{1,30}") ? action : "unknown";
        registry.counter("miser.audit.events", "action", safeAction, "outcome", tag(outcome)).increment();
    }

    /** A rejected request: missing_token, invalid_token or forbidden. */
    public void authFailure(String reason) {
        registry.counter("miser.auth.failures", "reason", tag(reason)).increment();
    }

    private static String tag(String value) {
        return value != null && SAFE_TAG.matcher(value).matches() ? value : "unknown";
    }
}
