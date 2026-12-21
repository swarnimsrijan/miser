package com.miser.moneyTracker.synthetic

import java.io.File
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlin.random.Random

/**
 * Deterministic, realistic **fake** financial history for tests, demos and the
 * dev cloud account (never real data). It produces a salaried person's bank
 * account and one credit card with:
 *  - salary on the 1st (with a yearly raise), rent on the 5th, utilities, phone
 *  - weekly groceries, dining/delivery with weekend bumps, cabs
 *  - subscriptions (Netflix, Spotify), a monthly SIP
 *  - card purchases (shopping, entertainment) paid off from the bank each month
 *    (a transfer pair the reconciler should link)
 *  - a festive-season (Oct/Nov) shopping spike and occasional refunds
 *
 * Narrations use merchants the categorizer knows, and the generator keeps
 * ground truth (expected spend per category per month) so tests can check
 * the whole pipeline: upload → parse → categorize → reconcile → series.
 */
class SyntheticLedger(
    val start: YearMonth,
    val months: Int,
    seed: Long = 42,
    private val monthlySalary: Double = 120_000.0,
) {
    enum class Source { BANK, CARD }

    data class Txn(
        val date: LocalDate,
        val narration: String,
        val amount: Double,
        val debit: Boolean,
        val source: Source,
        /** Category the app should assign; null for transfers and income. */
        val category: String?,
        val transfer: Boolean = false,
    )

    private val random = Random(seed)
    val transactions: List<Txn> = generate().sortedWith(compareBy({ it.date }, { it.source }))

    val end: YearMonth get() = start.plusMonths(months.toLong() - 1)

    /** Ground truth: net spend per category per month, transfers excluded. */
    fun expectedCategorySpend(): Map<String, Map<YearMonth, Double>> =
        transactions.filter { it.category != null && !it.transfer }
            .groupBy { it.category!! }
            .mapValues { (_, txns) ->
                txns.groupBy { YearMonth.from(it.date) }
                    .mapValues { (_, t) -> round2(t.sumOf { if (it.debit) it.amount else -it.amount }) }
            }

    fun expectedIncome(): Map<YearMonth, Double> =
        transactions.filter { !it.debit && it.category == null && !it.transfer }
            .groupBy { YearMonth.from(it.date) }.mapValues { (_, t) -> round2(t.sumOf { it.amount }) }

    // ------------------------------------------------------------- statements

    /** HDFC-style bank CSV with a running balance. */
    fun bankCsv(openingBalance: Double = 50_000.0): String {
        val sb = StringBuilder("Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance\n")
        var balance = openingBalance
        for (t in transactions.filter { it.source == Source.BANK }) {
            balance += if (t.debit) -t.amount else t.amount
            sb.append(DATE.format(t.date)).append(',').append(csv(t.narration)).append(',')
                .append(if (t.debit) money(t.amount) else "").append(',')
                .append(if (t.debit) "" else money(t.amount)).append(',')
                .append(money(balance)).append('\n')
        }
        return sb.toString()
    }

    /** Card CSV: positive = charge, negative = payment/refund. */
    fun cardCsv(): String {
        val sb = StringBuilder("Date,Description,Amount\n")
        for (t in transactions.filter { it.source == Source.CARD }) {
            sb.append(DATE.format(t.date)).append(',').append(csv(t.narration)).append(',')
                .append(money(if (t.debit) t.amount else -t.amount)).append('\n')
        }
        return sb.toString()
    }

    // -------------------------------------------------------------- generator

    private fun generate(): List<Txn> {
        val out = ArrayList<Txn>()
        for (k in 0 until months) {
            val month = start.plusMonths(k.toLong())
            val yearsIn = k / 12
            val salary = round2(monthlySalary * Math.pow(1.08, yearsIn.toDouble()))
            out += Txn(month.atDay(1), "NEFT CR ACME CORP SALARY ${month.month.name.take(3)}", salary, false, Source.BANK, null)
            out += Txn(month.atDay(5), "IMPS HOUSE RENT FLAT 402", 32_000.0, true, Source.BANK, "Bills")
            out += Txn(dayIn(month, 9), "BESCOM ELECTRICITY BILL", jitter(1_800.0, 0.25, seasonal(month, summerBoost = 0.5)), true, Source.BANK, "Bills")
            out += Txn(dayIn(month, 12), "AIRTEL POSTPAID BILL", 799.0, true, Source.BANK, "Bills")
            out += Txn(month.atDay(7), "NETFLIX SUBSCRIPTION", 649.0, true, Source.CARD, "Entertainment")
            out += Txn(month.atDay(15), "SPOTIFY PREMIUM", 119.0, true, Source.CARD, "Entertainment")
            out += Txn(month.atDay(10), "ZERODHA COIN MUTUAL FUND", 10_000.0, true, Source.BANK, "Investment")

            // weekly groceries
            for (week in weekStarts(month)) {
                out += Txn(week.plusDays(random.nextLong(0, 3)).coerceIn(month), "UPI BIGBASKET ORDER", jitter(2_400.0, 0.3), true, Source.BANK, "Food")
            }
            // dining / delivery, more on weekends
            for (day in 1..month.lengthOfMonth()) {
                val date = month.atDay(day)
                val weekend = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
                if (random.nextDouble() < if (weekend) 0.55 else 0.25) {
                    val (name, base) = listOf("UPI SWIGGY ORDER" to 420.0, "UPI ZOMATO ORDER" to 480.0, "STARBUCKS COFFEE" to 350.0)[random.nextInt(3)]
                    out += Txn(date, name, jitter(base, 0.35), true, Source.BANK, "Food")
                }
                if (random.nextDouble() < 0.18) {
                    out += Txn(date, "UPI UBER RIDE", jitter(260.0, 0.4), true, Source.BANK, "Commute")
                }
            }
            // card shopping, with a festive spike in Oct/Nov
            val festive = month.monthValue == 10 || month.monthValue == 11
            repeat(if (festive) 7 else 2 + random.nextInt(3)) {
                val (name, base) = listOf("AMAZON SHOPPING ORDER" to 1_800.0, "FLIPKART ORDER" to 2_200.0, "MYNTRA FASHION" to 1_500.0)[random.nextInt(3)]
                out += Txn(dayIn(month, 3 + random.nextInt(24)), name, jitter(base * if (festive) 1.8 else 1.0, 0.4), true, Source.CARD, "Shopping")
            }
            if (random.nextDouble() < 0.5) {
                out += Txn(dayIn(month, 20), "BOOKMYSHOW TICKETS", jitter(900.0, 0.3), true, Source.CARD, "Entertainment")
            }
            // an occasional refund on the card (same category, credit)
            if (random.nextDouble() < 0.3) {
                out += Txn(dayIn(month, 26), "AMAZON REFUND", jitter(700.0, 0.3), false, Source.CARD, "Shopping")
            }
        }
        // Pay last month's card spend from the bank on the 18th (a transfer pair).
        val cardByMonth = out.filter { it.source == Source.CARD }.groupBy { YearMonth.from(it.date) }
        for ((month, txns) in cardByMonth) {
            val due = round2(txns.sumOf { if (it.debit) it.amount else -it.amount })
            val payDate = month.plusMonths(1).atDay(18)
            if (YearMonth.from(payDate).isAfter(end) || due <= 0) continue
            out += Txn(payDate, "CC PAYMENT HDFC CARD XX4321", due, true, Source.BANK, null, transfer = true)
            out += Txn(payDate.plusDays(1), "PAYMENT RECEIVED THANK YOU", due, false, Source.CARD, null, transfer = true)
        }
        return out
    }

    private fun weekStarts(month: YearMonth) = (1..month.lengthOfMonth() step 7).map { month.atDay(it) }
    private fun dayIn(month: YearMonth, day: Int) = month.atDay(day.coerceIn(1, month.lengthOfMonth()))
    private fun LocalDate.coerceIn(month: YearMonth) = if (YearMonth.from(this) == month) this else month.atEndOfMonth()
    private fun seasonal(month: YearMonth, summerBoost: Double) = if (month.monthValue in 4..6) 1 + summerBoost else 1.0
    private fun jitter(base: Double, spread: Double, factor: Double = 1.0) =
        round2(base * factor * (1 + (random.nextDouble() * 2 - 1) * spread))

    companion object {
        private val DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        fun round2(v: Double) = BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).toDouble()
        private fun money(v: Double) = "\"" + "%,.2f".format(java.util.Locale.ENGLISH, v) + "\""
        private fun csv(s: String) = if (s.contains(',')) "\"$s\"" else s

        /**
         * Writes bank.csv and card.csv for uploading through the app (dev accounts, demos).
         *   ./gradlew syntheticStatements -Pmonths=18 -Pseed=7
         */
        @JvmStatic
        fun main(args: Array<String>) {
            val months = args.getOrNull(0)?.toInt() ?: 18
            val seed = args.getOrNull(1)?.toLong() ?: 42
            val outDir = File(args.getOrNull(2) ?: "build/synthetic").apply { mkdirs() }
            val ledger = SyntheticLedger(YearMonth.now().minusMonths(months.toLong()), months, seed)
            File(outDir, "bank.csv").writeText(ledger.bankCsv())
            File(outDir, "card.csv").writeText(ledger.cardCsv())
            println("Wrote ${ledger.transactions.size} synthetic transactions (${ledger.start}..${ledger.end}) to ${outDir.absolutePath}")
        }
    }
}
