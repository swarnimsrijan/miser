package com.miser.moneyTracker.repository.impl;

import com.miser.moneyTracker.dto.response.MethodSpend;
import com.miser.moneyTracker.dto.response.SpendSource;
import com.miser.moneyTracker.dto.response.UpiHandle;
import com.miser.moneyTracker.model.CategorySpendRow;
import com.miser.moneyTracker.model.MonthSourceCell;
import com.miser.moneyTracker.model.SourceSpend;
import com.miser.moneyTracker.model.SourceUpiHandle;
import com.miser.moneyTracker.model.enums.SourceKind;
import com.miser.moneyTracker.model.enums.SourceType;
import com.miser.moneyTracker.repository.SpendingBreakdownRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class SpendingBreakdownRepositoryImpl implements SpendingBreakdownRepository {

    private static final String SOURCE_KEY =
            "case when t.account_id is not null then 'ACCOUNT-' || t.account_id else 'CARD-' || t.credit_card_id end";

    /** Money out in the period, excluding transfers between the user's own accounts. */
    private static final String SPEND =
            "t.transaction_type = 'DEBIT' and t.is_transfer = false and t.transaction_date between :from and :to";

    private static final String BY_METHOD = "\n"
            + "            select coalesce(t.payment_method, 'OTHER') as method, sum(t.amount) as spent, count(*) as n\n"
            + "            from transactions t\n"
            + "            where t.user_id = :u and " + SPEND + "\n"
            + "            group by 1 order by 2 desc\n"
            + "            ";

    private static final String BY_CATEGORY = "\n"
            + "            select c.id as cat_id, coalesce(c.name, 'Uncategorized') as cat, sc.id as sub_id, sc.name as sub,\n"
            + "                   t.brand, sum(t.amount) as spent, count(*) as n\n"
            + "            from transactions t\n"
            + "            left join categories c on c.id = t.category_id\n"
            + "            left join sub_categories sc on sc.id = t.sub_category_id\n"
            + "            where t.user_id = :u and " + SPEND + "\n"
            + "            group by c.id, c.name, sc.id, sc.name, t.brand\n"
            + "            ";

    private static final String UPI_BY_SOURCE = "\n"
            + "            select " + SOURCE_KEY + " as k, sum(t.amount) as spent, count(*) as n\n"
            + "            from transactions t\n"
            + "            where t.user_id = :u and " + SPEND + " and t.payment_method = 'UPI'\n"
            + "            group by 1\n"
            + "            ";

    private static final String UPI_HANDLES = "\n"
            + "            select id, handle, app, case when account_id is not null then 'ACCOUNT-' || account_id else 'CARD-' || credit_card_id end as k\n"
            + "            from upi_ids where user_id = :u order by handle\n"
            + "            ";

    private static final String BY_MONTH_AND_SOURCE = "\n"
            + "            select extract(year from t.transaction_date)::int as y, extract(month from t.transaction_date)::int as m,\n"
            + "                   " + SOURCE_KEY + " as k,\n"
            + "                   sum(t.amount) as spent\n"
            + "            from transactions t\n"
            + "            where t.user_id = :u and " + SPEND + "\n"
            + "            group by 1, 2, 3\n"
            + "            ";

    private static final String SOURCES = "\n"
            + "        select 'ACCOUNT' as type, b.kind as kind, a.id, coalesce(nullif(trim(a.nickname), ''), b.name) as name, b.name as bank,\n"
            + "               a.account_number_masked as masked,\n"
            + "               coalesce(sum(t.amount) filter (where t.transaction_type = 'DEBIT'), 0) as spent,\n"
            + "               coalesce(sum(t.amount) filter (where t.transaction_type = 'CREDIT'), 0) as received,\n"
            + "               count(t.id) filter (where t.transaction_type = 'DEBIT') as n\n"
            + "        from accounts a join banks b on b.id = a.bank_id\n"
            + "        left join transactions t on t.account_id = a.id and t.is_transfer = false\n"
            + "             and t.transaction_date between :from and :to\n"
            + "        where a.user_id = :u\n"
            + "        group by a.id, a.nickname, b.name, b.kind, a.account_number_masked\n"
            + "        union all\n"
            + "        select 'CARD', 'CARD', c.id, coalesce(nullif(trim(c.card_name), ''), b.name), b.name, c.masked_number,\n"
            + "               coalesce(sum(t.amount) filter (where t.transaction_type = 'DEBIT'), 0),\n"
            + "               coalesce(sum(t.amount) filter (where t.transaction_type = 'CREDIT'), 0),\n"
            + "               count(t.id) filter (where t.transaction_type = 'DEBIT')\n"
            + "        from credit_cards c join banks b on b.id = c.bank_id\n"
            + "        left join transactions t on t.credit_card_id = c.id and t.is_transfer = false\n"
            + "             and t.transaction_date between :from and :to\n"
            + "        where c.user_id = :u\n"
            + "        group by c.id, c.card_name, b.name, c.masked_number\n"
            + "        ";

    private final JdbcClient jdbc;

    @Override
    public List<MethodSpend> spendByMethod(long userId, LocalDate from, LocalDate to) {
        return jdbc.sql(BY_METHOD).params(range(userId, from, to)).query((rs, row) -> MethodSpend.builder()
                .method(rs.getString("method"))
                .spent(rs.getBigDecimal("spent"))
                .transactionCount(rs.getLong("n"))
                .build()).list();
    }

    @Override
    public List<CategorySpendRow> spendByCategory(long userId, LocalDate from, LocalDate to) {
        return jdbc.sql(BY_CATEGORY).params(range(userId, from, to)).query((rs, row) -> new CategorySpendRow(
                (Long) rs.getObject("cat_id"), rs.getString("cat"), (Long) rs.getObject("sub_id"), rs.getString("sub"),
                rs.getString("brand"), rs.getBigDecimal("spent"), rs.getLong("n"))).list();
    }

    @Override
    public List<SourceSpend> upiSpendBySource(long userId, LocalDate from, LocalDate to) {
        return jdbc.sql(UPI_BY_SOURCE).params(range(userId, from, to)).query((rs, row) ->
                new SourceSpend(rs.getString("k"), rs.getBigDecimal("spent"), rs.getLong("n"))).list();
    }

    @Override
    public List<SourceUpiHandle> findUpiHandles(long userId) {
        return jdbc.sql(UPI_HANDLES).param("u", userId).query((rs, row) -> new SourceUpiHandle(rs.getString("k"),
                UpiHandle.builder().id(rs.getLong("id")).handle(rs.getString("handle")).app(rs.getString("app")).build()))
                .list();
    }

    @Override
    public List<MonthSourceCell> spendByMonthAndSource(long userId, LocalDate from, LocalDate to) {
        return jdbc.sql(BY_MONTH_AND_SOURCE).params(range(userId, from, to)).query((rs, row) -> new MonthSourceCell(
                YearMonth.of(rs.getInt("y"), rs.getInt("m")), rs.getString("k"), rs.getBigDecimal("spent"))).list();
    }

    @Override
    public List<SpendSource> sources(long userId, LocalDate from, LocalDate to) {
        return jdbc.sql(SOURCES).params(range(userId, from, to)).query((rs, row) -> {
            SourceType type = SourceType.valueOf(rs.getString("type"));
            long id = rs.getLong("id");
            return SpendSource.builder()
                    .key(type + "-" + id)
                    .type(type)
                    .kind(SourceKind.valueOf(rs.getString("kind")))
                    .id(id)
                    .name(rs.getString("name"))
                    .bank(rs.getString("bank"))
                    .masked(rs.getString("masked"))
                    .spent(rs.getBigDecimal("spent"))
                    .received(rs.getBigDecimal("received"))
                    .transactionCount(rs.getLong("n"))
                    .build();
        }).list();
    }

    private static Map<String, Object> range(long userId, LocalDate from, LocalDate to) {
        return Map.of("u", userId, "from", from, "to", to);
    }
}
