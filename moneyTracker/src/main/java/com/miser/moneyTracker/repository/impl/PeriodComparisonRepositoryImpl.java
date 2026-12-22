package com.miser.moneyTracker.repository.impl;

import com.miser.moneyTracker.dto.response.PeriodTotals;
import com.miser.moneyTracker.model.BucketSpend;
import com.miser.moneyTracker.model.BucketSpendIncome;
import com.miser.moneyTracker.model.CategoryComparisonRow;
import com.miser.moneyTracker.repository.PeriodComparisonRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class PeriodComparisonRepositoryImpl implements PeriodComparisonRepository {

    private static final String TOTALS = "\n"
            + "        select coalesce(sum(t.amount) filter (where t.transaction_type = 'DEBIT'), 0) as spent,\n"
            + "               coalesce(sum(t.amount) filter (where t.transaction_type = 'CREDIT'), 0) as income,\n"
            + "               count(*) filter (where t.transaction_type = 'DEBIT') as n\n"
            + "        from transactions t\n"
            + "        where t.user_id = :u and t.is_transfer = false and t.transaction_date between :from and :to\n"
            + "        ";

    private static final String CATEGORY_COMPARISON = "\n"
            + "            select c.id as cat_id, coalesce(c.name, 'Uncategorized') as cat, sc.id as sub_id, sc.name as sub,\n"
            + "                   coalesce(sum(t.amount) filter (where t.transaction_date between :cf and :ct), 0) as now,\n"
            + "                   coalesce(sum(t.amount) filter (where t.transaction_date between :pf and :pt), 0) as before\n"
            + "            from transactions t\n"
            + "            left join categories c on c.id = t.category_id\n"
            + "            left join sub_categories sc on sc.id = t.sub_category_id\n"
            + "            where t.user_id = :u and t.transaction_type = 'DEBIT' and t.is_transfer = false\n"
            + "              and (t.transaction_date between :cf and :ct or t.transaction_date between :pf and :pt)\n"
            + "            group by c.id, c.name, sc.id, sc.name\n"
            + "            ";

    private final JdbcClient jdbc;

    @Override
    public PeriodTotals totals(long userId, LocalDate from, LocalDate to) {
        return jdbc.sql(TOTALS).param("u", userId).param("from", from).param("to", to).query((rs, row) ->
                PeriodTotals.builder()
                        .from(from)
                        .to(to)
                        .spent(rs.getBigDecimal("spent"))
                        .income(rs.getBigDecimal("income"))
                        .transactionCount(rs.getLong("n"))
                        .build()).single();
    }

    @Override
    public List<CategoryComparisonRow> categoryComparison(long userId, LocalDate currentFrom, LocalDate currentTo,
                                                          LocalDate previousFrom, LocalDate previousTo) {
        return jdbc.sql(CATEGORY_COMPARISON).param("u", userId)
                .param("cf", currentFrom).param("ct", currentTo)
                .param("pf", previousFrom).param("pt", previousTo)
                .query((rs, row) -> new CategoryComparisonRow((Long) rs.getObject("cat_id"), rs.getString("cat"),
                        (Long) rs.getObject("sub_id"), rs.getString("sub"),
                        rs.getBigDecimal("now"), rs.getBigDecimal("before")))
                .list();
    }

    @Override
    public List<BucketSpendIncome> spendAndIncomeBy(String unit, long userId, LocalDate from, LocalDate to) {
        return jdbc.sql("\n"
                        + "            select date_trunc('" + unit + "', t.transaction_date)::date as b,\n"
                        + "                   coalesce(sum(t.amount) filter (where t.transaction_type = 'DEBIT'), 0) as spent,\n"
                        + "                   coalesce(sum(t.amount) filter (where t.transaction_type = 'CREDIT'), 0) as income\n"
                        + "            from transactions t\n"
                        + "            where t.user_id = :u and t.is_transfer = false and t.transaction_date between :from and :to\n"
                        + "            group by 1\n"
                        + "            ")
                .param("u", userId).param("from", from).param("to", to)
                .query((rs, row) -> new BucketSpendIncome(rs.getObject("b", LocalDate.class),
                        rs.getBigDecimal("spent"), rs.getBigDecimal("income")))
                .list();
    }

    @Override
    public List<BucketSpend> spendBy(String unit, long userId, LocalDate from, LocalDate to) {
        return jdbc.sql("\n"
                        + "            select date_trunc('" + unit + "', t.transaction_date)::date as b, sum(t.amount) as spent\n"
                        + "            from transactions t\n"
                        + "            where t.user_id = :u and t.transaction_type = 'DEBIT' and t.is_transfer = false\n"
                        + "              and t.transaction_date between :from and :to\n"
                        + "            group by 1\n"
                        + "            ")
                .param("u", userId).param("from", from).param("to", to)
                .query((rs, row) -> new BucketSpend(rs.getObject("b", LocalDate.class), rs.getBigDecimal("spent")))
                .list();
    }
}
