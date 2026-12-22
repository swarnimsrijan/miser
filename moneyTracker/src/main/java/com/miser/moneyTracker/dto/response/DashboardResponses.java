package com.miser.moneyTracker.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Typed dashboard responses (same JSON shape as before, now described in the OpenAPI spec). */
public final class DashboardResponses {

    private DashboardResponses() {}

    public record Summary(LocalDate from, LocalDate to, BigDecimal totalIncome, BigDecimal totalExpense,
                          BigDecimal net, BigDecimal savingsRatePercent) {}

    public record CategorySpend(String category, BigDecimal totalSpent, long transactionCount) {}

    public record MonthlyFlow(String month, BigDecimal income, BigDecimal expense, BigDecimal net) {}

    public record MerchantSpend(String merchant, BigDecimal totalSpent, long transactionCount) {}

    public record Networth(BigDecimal bankBalances, BigDecimal creditCardOutstanding, BigDecimal networth,
                           String note) {}

    public record Cashflow(LocalDate from, LocalDate to, BigDecimal totalIncome, BigDecimal totalExpense,
                           BigDecimal net, BigDecimal savingsRatePercent, List<MonthlyFlow> monthly) {}
}
