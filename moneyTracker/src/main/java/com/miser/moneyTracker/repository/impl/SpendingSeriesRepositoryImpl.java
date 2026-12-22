package com.miser.moneyTracker.repository.impl;

import com.miser.moneyTracker.model.CategoryMonthTotal;
import com.miser.moneyTracker.repository.SpendingSeriesRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class SpendingSeriesRepositoryImpl implements SpendingSeriesRepository {

    private static final String CATEGORY_MONTH_TOTALS =
            "\n" +
            "            select date_trunc('month', t.transaction_date)::date as m, t.category_id, c.name as category,\n" +
            "                   coalesce(sum(case when t.transaction_type = 'DEBIT' then t.amount end), 0) as debit,\n" +
            "                   coalesce(sum(case when t.transaction_type = 'CREDIT' then t.amount end), 0) as credit\n" +
            "            from transactions t left join categories c on c.id = t.category_id\n" +
            "            where t.user_id = :u and not t.is_transfer and t.transaction_date between :from and :to\n" +
            "            group by 1, t.category_id, c.name\n" +
            "            ";

    private final JdbcClient jdbc;

    @Override
    public List<CategoryMonthTotal> findCategoryMonthTotals(long userId, LocalDate from, LocalDate to) {
        return jdbc.sql(CATEGORY_MONTH_TOTALS).param("u", userId).param("from", from).param("to", to)
                .query((rs, rowNum) -> new CategoryMonthTotal(YearMonth.from(rs.getObject("m", LocalDate.class)),
                        rs.getObject("category_id", Long.class),
                        rs.getString("category"), rs.getBigDecimal("debit").doubleValue(),
                        rs.getBigDecimal("credit").doubleValue()))
                .list();
    }
}
