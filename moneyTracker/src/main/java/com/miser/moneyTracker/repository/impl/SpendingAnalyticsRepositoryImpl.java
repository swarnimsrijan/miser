package com.miser.moneyTracker.repository.impl;

import com.miser.moneyTracker.model.CategorySpend;
import com.miser.moneyTracker.model.DebitRow;
import com.miser.moneyTracker.model.MonthFlow;
import com.miser.moneyTracker.repository.SpendingAnalyticsRepository;
import com.miser.moneyTracker.util.MoneyUtils;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SpendingAnalyticsRepositoryImpl implements SpendingAnalyticsRepository {

    private static final String LATEST_TRANSACTION_DATE =
            "select max(transaction_date) from transactions where user_id = :u";

    private static final String MONTHLY_FLOWS =
            "\n" +
            "            select date_trunc('month', transaction_date)::date as m,\n" +
            "                   coalesce(sum(case when transaction_type = 'CREDIT' then amount end), 0) as income,\n" +
            "                   coalesce(sum(case when transaction_type = 'DEBIT' then amount end), 0) as expense\n" +
            "            from transactions\n" +
            "            where user_id = :u and not is_transfer and transaction_date between :from and :to\n" +
            "            group by 1 order by 1\n" +
            "            ";

    private static final String CATEGORY_SPEND =
            "\n" +
            "            select t.category_id, coalesce(c.name, 'Uncategorized') as name,\n" +
            "                   sum(case when t.transaction_type = 'DEBIT' then t.amount else -t.amount end) as net\n" +
            "            from transactions t left join categories c on c.id = t.category_id\n" +
            "            where t.user_id = :u and not t.is_transfer and t.transaction_date between :from and :to\n" +
            "            group by t.category_id, c.name\n" +
            "            -- income categories net negative and drop out here\n" +
            "            having sum(case when t.transaction_type = 'DEBIT' then t.amount else -t.amount end) > 0\n" +
            "            order by net desc\n" +
            "            ";

    private static final String DEBITS =
            "\n" +
            "            select t.transaction_date, t.amount, t.description, m.name as merchant, c.name as category\n" +
            "            from transactions t\n" +
            "            left join merchants m on m.id = t.merchant_id\n" +
            "            left join categories c on c.id = t.category_id\n" +
            "            where t.user_id = :u and t.transaction_type = 'DEBIT' and not t.is_transfer\n" +
            "              and t.transaction_date between :from and :to\n" +
            "            order by t.transaction_date\n" +
            "            ";

    private final JdbcClient jdbc;

    @Override
    public Optional<LocalDate> findLatestTransactionDate(long userId) {
        return jdbc.sql(LATEST_TRANSACTION_DATE).param("u", userId).query(LocalDate.class).optional();
    }

    @Override
    public List<MonthFlow> findMonthlyFlows(long userId, LocalDate from, LocalDate to) {
        return jdbc.sql(MONTHLY_FLOWS).param("u", userId).param("from", from).param("to", to)
                .query((rs, rowNum) -> new MonthFlow(YearMonth.from(rs.getObject("m", LocalDate.class)),
                        rs.getBigDecimal("income"), rs.getBigDecimal("expense")))
                .list();
    }

    @Override
    public List<CategorySpend> findCategorySpend(long userId, LocalDate from, LocalDate to) {
        return jdbc.sql(CATEGORY_SPEND).param("u", userId).param("from", from).param("to", to)
                .query((rs, rowNum) -> new CategorySpend(rs.getObject("category_id", Long.class),
                        rs.getString("name"), rs.getBigDecimal("net")))
                .list();
    }

    @Override
    public List<DebitRow> findDebits(long userId, LocalDate from, LocalDate to) {
        return jdbc.sql(DEBITS).param("u", userId).param("from", from).param("to", to)
                .query((rs, rowNum) -> new DebitRow(rs.getObject("transaction_date", LocalDate.class),
                        MoneyUtils.money(rs.getBigDecimal("amount")), rs.getString("description"),
                        rs.getString("merchant"), rs.getString("category")))
                .list();
    }
}
