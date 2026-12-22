package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.response.DashboardResponses;

import java.time.LocalDate;
import java.util.List;

public interface DashboardService {

    /** Income, expense, net and savings rate for the period (default: current month). */
    DashboardResponses.Summary getSummary(LocalDate from, LocalDate to);

    /** Spend grouped by category (default: current month). */
    List<DashboardResponses.CategorySpend> getByCategory(LocalDate from, LocalDate to);

    /** Income/expense/net per month (default: last 12 months). */
    List<DashboardResponses.MonthlyFlow> getMonthly(LocalDate from, LocalDate to);

    /** Top merchants by spend (default: current month, top 10). */
    List<DashboardResponses.MerchantSpend> getByMerchant(LocalDate from, LocalDate to, int limit);

    /** Bank balances (latest running balance per account) minus credit card outstanding. */
    DashboardResponses.Networth getNetworth();

    /** Money in vs out for the period plus the monthly trend. */
    DashboardResponses.Cashflow getCashflow(LocalDate from, LocalDate to);
}
