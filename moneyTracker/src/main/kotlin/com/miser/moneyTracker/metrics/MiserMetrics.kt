package com.miser.moneyTracker.metrics

import com.miser.moneyTracker.parser.StatementPasswordException
import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry
import org.springframework.stereotype.Component

/**
 * Business metrics, exported at /actuator/prometheus on the internal
 * management port. Tags are low-cardinality on purpose (no user ids, file
 * names or amounts): issuer codes and layout ids come from fixed lists.
 */
@Component
class MiserMetrics(private val registry: MeterRegistry) {

    /** A statement parsed successfully. */
    fun statementParsed(kind: String, type: String, issuer: String?, layout: String?, transactions: Long) {
        counter("miser.statements.uploaded", "result", "parsed", "kind", kind, "type", type,
            "issuer", tag(issuer), "layout", tag(layout)).increment()
        registry.summary("miser.statements.transactions", "kind", kind, "issuer", tag(issuer))
            .record(transactions.toDouble())
    }

    /** A statement could not be parsed; [issuerHint] is the linked bank (the document's issuer is unknown). */
    fun statementFailed(kind: String, type: String, issuerHint: String?, error: Throwable) {
        val reason = when (error) {
            is StatementPasswordException -> error.reason.name.lowercase()
            else -> "parse_error"
        }
        counter("miser.statements.uploaded", "result", "failed", "kind", kind, "type", type,
            "issuer", tag(issuerHint), "layout", "none").increment()
        counter("miser.statements.parse.failures", "kind", kind, "type", type, "issuer", tag(issuerHint),
            "reason", reason).increment()
    }

    fun reconciliationPairs(pairs: Int) {
        if (pairs > 0) counter("miser.reconciliation.pairs").increment(pairs.toDouble())
    }

    fun accountDeleted(result: String) = counter("miser.accounts.deleted", "result", result).increment()

    fun dataExported(withFiles: Boolean) = counter("miser.data.exports", "files", withFiles.toString()).increment()

    private fun counter(name: String, vararg tags: String): Counter = registry.counter(name, *tags)

    private fun tag(value: String?): String =
        value?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{1,40}")) } ?: "unknown"
}
