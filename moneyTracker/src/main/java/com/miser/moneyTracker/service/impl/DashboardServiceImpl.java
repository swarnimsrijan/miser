package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.dto.response.DashboardResponses;
import com.miser.moneyTracker.model.enums.TransactionType;
import com.miser.moneyTracker.repository.TransactionRepository;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.DashboardService;

import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Timed(value = "miser.query", description = "Service method latency (reads and reports)")
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final TransactionRepository transactionRepository;
    private final CurrentUserService currentUserService;

    /** Income, expense, net and savings rate for the period (default: current month). */
    @Override
    public DashboardResponses.Summary getSummary(LocalDate from, LocalDate to) {
        LocalDate start = from != null ? from : YearMonth.now().atDay(1);
        LocalDate end = to != null ? to : LocalDate.now();
        Long userId = currentUserService.getCurrentUserId();

        BigDecimal income = transactionRepository.sumByType(userId, TransactionType.CREDIT, start, end);
        BigDecimal expense = transactionRepository.sumByType(userId, TransactionType.DEBIT, start, end);
        BigDecimal net = income.subtract(expense);
        BigDecimal savingsRate = income.signum() > 0
                ? net.multiply(BigDecimal.valueOf(100)).divide(income, 1, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return new DashboardResponses.Summary(start, end, income, expense, net, savingsRate);
    }

    /** Spend grouped by category (default: current month). */
    @Override
    public List<DashboardResponses.CategorySpend> getByCategory(LocalDate from, LocalDate to) {
        LocalDate start = from != null ? from : YearMonth.now().atDay(1);
        LocalDate end = to != null ? to : LocalDate.now();
        Long userId = currentUserService.getCurrentUserId();

        List<DashboardResponses.CategorySpend> result = new ArrayList<>();
        for (Object[] row : transactionRepository.totalsByCategory(
                userId, TransactionType.DEBIT, start, end)) {
            result.add(new DashboardResponses.CategorySpend(
                    (String) row[0], (BigDecimal) row[1], ((Number) row[2]).longValue()));
        }
        return result;
    }

    /** Income/expense/net per month (default: last 12 months). */
    @Override
    public List<DashboardResponses.MonthlyFlow> getMonthly(LocalDate from, LocalDate to) {
        LocalDate end = to != null ? to : LocalDate.now();
        LocalDate start = from != null ? from : YearMonth.from(end).minusMonths(11).atDay(1);
        Long userId = currentUserService.getCurrentUserId();

        Map<YearMonth, BigDecimal[]> byMonth = new LinkedHashMap<>();
        for (Object[] row : transactionRepository.monthlyTotals(userId, start, end)) {
            YearMonth month = YearMonth.of((Integer) row[0], (Integer) row[1]);
            BigDecimal[] flows = byMonth.computeIfAbsent(month,
                    m -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            if (row[2] == TransactionType.CREDIT) {
                flows[0] = flows[0].add((BigDecimal) row[3]);
            } else {
                flows[1] = flows[1].add((BigDecimal) row[3]);
            }
        }

        List<DashboardResponses.MonthlyFlow> result = new ArrayList<>();
        byMonth.forEach((month, flows) -> result.add(new DashboardResponses.MonthlyFlow(
                month.toString(), flows[0], flows[1], flows[0].subtract(flows[1]))));
        return result;
    }

    /** Top merchants by spend (default: current month, top 10). */
    @Override
    public List<DashboardResponses.MerchantSpend> getByMerchant(LocalDate from, LocalDate to, int limit) {
        LocalDate start = from != null ? from : YearMonth.now().atDay(1);
        LocalDate end = to != null ? to : LocalDate.now();
        Long userId = currentUserService.getCurrentUserId();

        List<DashboardResponses.MerchantSpend> result = new ArrayList<>();
        for (Object[] row : transactionRepository.totalsByMerchant(
                userId, TransactionType.DEBIT, start, end, PageRequest.of(0, Math.min(limit, 100)))) {
            result.add(new DashboardResponses.MerchantSpend(
                    (String) row[0], (BigDecimal) row[1], ((Number) row[2]).longValue()));
        }
        return result;
    }

    /** Bank balances (latest running balance per account) minus credit card outstanding. */
    @Override
    public DashboardResponses.Networth getNetworth() {
        Long userId = currentUserService.getCurrentUserId();
        BigDecimal bankBalances = transactionRepository.latestBalancesTotal(userId);
        BigDecimal cardOutstanding = transactionRepository.creditCardOutstanding(userId);

        return new DashboardResponses.Networth(bankBalances, cardOutstanding, bankBalances.subtract(cardOutstanding),
                "Based on statement running balances and parsed card transactions");
    }

    /** Money in vs out for the period plus the monthly trend. */
    @Override
    public DashboardResponses.Cashflow getCashflow(LocalDate from, LocalDate to) {
        DashboardResponses.Summary s = getSummary(from, to);
        return new DashboardResponses.Cashflow(s.from(), s.to(), s.totalIncome(), s.totalExpense(), s.net(),
                s.savingsRatePercent(), getMonthly(from, to));
    }
}
