package com.miser.moneyTracker.repository.impl;

import com.miser.moneyTracker.dto.response.PayeeRuleResponse;
import com.miser.moneyTracker.model.PayeeRuleEntry;
import com.miser.moneyTracker.model.TransactionPayee;
import com.miser.moneyTracker.repository.PayeeRuleRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PayeeRuleRepositoryImpl implements PayeeRuleRepository {

    /** SQL twin of {@code PayeeText.normalize}, padded with spaces for word-start matching. */
    public static final String NORMALIZED_SQL =
            "(' ' || trim(regexp_replace(lower(coalesce(t.description, '')), '[^a-z0-9]+', ' ', 'g')) || ' ')";

    // :p is normalized (letters, digits, spaces), so it has no LIKE wildcards to escape.
    private static final String MATCHES = NORMALIZED_SQL + " like ('% ' || :p || '%')";

    private static final String SELECT_RULES = "\n"
            + "            select r.id, r.pattern, r.category_id, c.name as category, r.sub_category_id,\n"
            + "                   sc.name as sub_category, r.brand, r.updated_at\n"
            + "            from payee_rules r join categories c on c.id = r.category_id\n"
            + "            left join sub_categories sc on sc.id = r.sub_category_id";

    private static final String UPSERT = "\n"
            + "            insert into payee_rules (user_id, pattern, category_id, sub_category_id, brand)\n"
            + "            values (:u, :p, :c, :s, :b)\n"
            + "            on conflict (user_id, pattern) do update\n"
            + "               set category_id = excluded.category_id, sub_category_id = excluded.sub_category_id,\n"
            + "                   brand = excluded.brand, updated_at = now()\n"
            + "            returning id\n"
            + "            ";

    private static final String DELETE = "delete from payee_rules where id = :id and user_id = :u";

    private static final String ENTRIES =
            "select pattern, category_id, sub_category_id, brand from payee_rules where user_id = :u";

    private static final String OTHER_PATTERNS = "select pattern from payee_rules where user_id = :u and pattern <> :p";

    private static final String TRANSACTION_PAYEE = "\n"
            + "            select t.description, m.normalized_name from transactions t\n"
            + "            left join merchants m on m.id = t.merchant_id\n"
            + "            where t.id = :id and t.user_id = :u\n"
            + "            ";

    private final JdbcClient jdbc;

    @Override
    public List<PayeeRuleResponse> findAllByUserId(long userId) {
        return jdbc.sql(SELECT_RULES + " where r.user_id = :u order by r.pattern")
                .param("u", userId).query(PayeeRuleRepositoryImpl::toResponse).list();
    }

    @Override
    public PayeeRuleResponse findByIdAndUserId(long id, long userId) {
        return jdbc.sql(SELECT_RULES + " where r.id = :id and r.user_id = :u").param("id", id).param("u", userId).query(PayeeRuleRepositoryImpl::toResponse).single();
    }

    @Override
    public long upsert(long userId, String pattern, Long categoryId, Long subCategoryId, String brand) {
        return jdbc.sql(UPSERT)
                .param("u", userId).param("p", pattern).param("c", categoryId).param("s", subCategoryId).param("b", brand)
                .query(Long.class).single();
    }

    @Override
    public int recategorizeMatching(long userId, String pattern, List<String> excluded,
                                    Long categoryId, Long subCategoryId, String brand) {
        Map<String, Object> params = exclusionParams(excluded);
        return jdbc.sql("\n"
                        + "            update transactions t set category_id = :c, sub_category_id = :s, brand = :b\n"
                        + "            where t.user_id = :u and " + MATCHES + " " + exclusionSql(params) + "\n"
                        + "            ")
                .params(params).param("u", userId).param("p", pattern).param("c", categoryId).param("s", subCategoryId)
                .param("b", brand).update();
    }

    @Override
    public int countMatching(long userId, String pattern, List<String> excluded) {
        Map<String, Object> params = exclusionParams(excluded);
        return jdbc.sql("select count(*) from transactions t where t.user_id = :u and " + MATCHES + " " + exclusionSql(params))
                .params(params).param("u", userId).param("p", pattern).query(Integer.class).single();
    }

    @Override
    public int delete(long userId, long id) {
        return jdbc.sql(DELETE).param("id", id).param("u", userId).update();
    }

    @Override
    public List<PayeeRuleEntry> findEntries(long userId) {
        return jdbc.sql(ENTRIES).param("u", userId).query((rs, row) ->
                new PayeeRuleEntry(rs.getString(1), rs.getLong(2), (Long) rs.getObject(3), rs.getString(4))).list();
    }

    @Override
    public List<String> findOtherPatterns(long userId, String pattern) {
        return jdbc.sql(OTHER_PATTERNS).param("u", userId).param("p", pattern).query(String.class).list();
    }

    @Override
    public Optional<TransactionPayee> findTransactionPayee(long userId, long transactionId) {
        return jdbc.sql(TRANSACTION_PAYEE).param("id", transactionId).param("u", userId)
                .query((rs, row) -> new TransactionPayee(rs.getString(1), rs.getString(2)))
                .optional();
    }

    /** One bound LIKE parameter per excluded name: {@code x0}, {@code x1}, ... */
    private static Map<String, Object> exclusionParams(List<String> excluded) {
        Map<String, Object> params = new LinkedHashMap<>();
        for (int i = 0; i < excluded.size(); i++) params.put("x" + i, "% " + excluded.get(i) + "%");
        return params;
    }

    private static String exclusionSql(Map<String, Object> params) {
        StringBuilder sql = new StringBuilder();
        for (String key : params.keySet()) sql.append(" and ").append(NORMALIZED_SQL).append(" not like :").append(key);
        return sql.toString();
    }

    private static PayeeRuleResponse toResponse(ResultSet rs, int row) throws SQLException {
        return PayeeRuleResponse.builder()
                .id(rs.getLong("id"))
                .pattern(rs.getString("pattern"))
                .categoryId(rs.getLong("category_id"))
                .category(rs.getString("category"))
                .subCategoryId((Long) rs.getObject("sub_category_id"))
                .subCategory(rs.getString("sub_category"))
                .brand(rs.getString("brand"))
                .updatedAt(rs.getTimestamp("updated_at").toLocalDateTime())
                .build();
    }
}
