package com.miser.moneyTracker.repository.impl;

import com.miser.moneyTracker.model.SuggestionFeedback;
import com.miser.moneyTracker.model.enums.FeedbackAction;
import com.miser.moneyTracker.repository.SuggestionRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.AbstractMap.SimpleEntry;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class SuggestionRepositoryImpl implements SuggestionRepository {

    private static final String UPSERT_FEEDBACK =
            "\n" +
            "            insert into suggestion_feedback (user_id, suggestion_key, rule, action, updated_at)\n" +
            "            values (:u, :k, :r, :a, now())\n" +
            "            on conflict (user_id, suggestion_key) do update set action = excluded.action, updated_at = now()\n" +
            "            ";

    private static final String DELIVERY_BY_MONTH =
            "\n" +
            "            select date_trunc('month', t.transaction_date)::date as m, sum(t.amount) as amount\n" +
            "            from transactions t join sub_categories sc on sc.id = t.sub_category_id\n" +
            "            where t.user_id = :u and sc.name = 'Delivery' and t.transaction_type = 'DEBIT' and not t.is_transfer\n" +
            "              and t.transaction_date between :from and :to\n" +
            "            group by 1\n" +
            "            ";

    private static final String FEEDBACK =
            "select suggestion_key, action, updated_at from suggestion_feedback where user_id = :u";

    private final JdbcClient jdbc;

    @Override
    public void upsertFeedback(long userId, String key, String rule, String action) {
        jdbc.sql(UPSERT_FEEDBACK).param("u", userId).param("k", key).param("r", rule).param("a", action).update();
    }

    @Override
    public Map<String, SuggestionFeedback> findFeedback(long userId) {
        List<SimpleEntry<String, SuggestionFeedback>> rows = jdbc.sql(FEEDBACK)
                .param("u", userId)
                .query((rs, rowNum) -> new SimpleEntry<>(rs.getString("suggestion_key"),
                        new SuggestionFeedback(FeedbackAction.valueOf(rs.getString("action")),
                                rs.getObject("updated_at", LocalDateTime.class))))
                .list();
        return toMap(rows);
    }

    @Override
    public Map<YearMonth, Double> findDeliverySpendByMonth(long userId, LocalDate from, LocalDate to) {
        List<SimpleEntry<YearMonth, Double>> rows = jdbc.sql(DELIVERY_BY_MONTH)
                .param("u", userId).param("from", from).param("to", to)
                .query((rs, rowNum) -> new SimpleEntry<>(YearMonth.from(rs.getObject("m", LocalDate.class)),
                        rs.getBigDecimal("amount").doubleValue()))
                .list();
        return toMap(rows);
    }

    /** In row order; a later duplicate key replaces an earlier one. */
    private static <K, V> Map<K, V> toMap(List<SimpleEntry<K, V>> rows) {
        Map<K, V> map = new LinkedHashMap<>();
        for (SimpleEntry<K, V> row : rows) map.put(row.getKey(), row.getValue());
        return map;
    }
}
