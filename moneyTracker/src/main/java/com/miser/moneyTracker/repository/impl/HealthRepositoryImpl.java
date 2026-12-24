package com.miser.moneyTracker.repository.impl;

import com.miser.moneyTracker.dto.response.HealthLabelResponse;
import com.miser.moneyTracker.model.HealthSpendRow;
import com.miser.moneyTracker.model.enums.HealthLabel;
import com.miser.moneyTracker.repository.HealthRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** {@link HealthRepository} with plain SQL; every query is scoped by the user id. */
@Repository
@RequiredArgsConstructor
public class HealthRepositoryImpl implements HealthRepository {

    private static final String LABELS = """
            select c.id as category_id, c.name as category, s.id as sub_category_id, s.name as sub_category,
                   s.health as default_label, coalesce(u.label, s.health) as label, u.label is not null as custom
            from sub_categories s
            join categories c on c.id = s.category_id
            left join user_health_labels u on u.sub_category_id = s.id and u.user_id = :u
            """;

    private static final String SAVE = """
            insert into user_health_labels (user_id, sub_category_id, label)
            values (:u, :s, :label)
            on conflict (user_id, sub_category_id) do update set label = excluded.label, updated_at = now()
            """;

    private static final String DELETE = "delete from user_health_labels where user_id = :u and sub_category_id = :s";

    // A sub-category's label: the user's override, else its default. Without a
    // sub-category, the category's default; uncategorised spending is neutral.
    private static final String SPENDING = """
            select c.id as category_id, c.name as category, s.id as sub_category_id, s.name as sub_category,
                   coalesce(u.label, s.health, c.health, 'NEUTRAL') as label,
                   coalesce(sum(t.amount) filter (where t.transaction_date between :from and :to), 0) as spent,
                   coalesce(sum(t.amount) filter (where t.transaction_date between :pfrom and :pto), 0) as previous,
                   count(*) filter (where t.transaction_date between :from and :to) as n
            from transactions t
            left join categories c on c.id = t.category_id
            left join sub_categories s on s.id = t.sub_category_id
            left join user_health_labels u on u.user_id = t.user_id and u.sub_category_id = t.sub_category_id
            where t.user_id = :u and t.transaction_type = 'DEBIT' and t.is_transfer = false
              and (t.transaction_date between :from and :to or t.transaction_date between :pfrom and :pto)
            group by c.id, c.name, s.id, s.name, coalesce(u.label, s.health, c.health, 'NEUTRAL')
            """;

    private final JdbcClient jdbc;

    @Override
    public List<HealthLabelResponse> findLabels(long userId) {
        return jdbc.sql(LABELS + "order by c.name, s.name").param("u", userId).query(HealthRepositoryImpl::label).list();
    }

    @Override
    public HealthLabelResponse findLabel(long userId, long subCategoryId) {
        return jdbc.sql(LABELS + "where s.id = :s").param("u", userId).param("s", subCategoryId)
                .query(HealthRepositoryImpl::label).optional().orElse(null);
    }

    @Override
    public void saveLabel(long userId, long subCategoryId, HealthLabel label) {
        jdbc.sql(SAVE).param("u", userId).param("s", subCategoryId).param("label", label.name()).update();
    }

    @Override
    public int deleteLabel(long userId, long subCategoryId) {
        return jdbc.sql(DELETE).param("u", userId).param("s", subCategoryId).update();
    }

    @Override
    public List<HealthSpendRow> spending(long userId, LocalDate from, LocalDate to, LocalDate previousFrom,
                                         LocalDate previousTo) {
        return jdbc.sql(SPENDING).param("u", userId).param("from", from).param("to", to)
                .param("pfrom", previousFrom).param("pto", previousTo)
                .query((rs, n) -> HealthSpendRow.builder()
                        .categoryId(nullableLong(rs, "category_id"))
                        .category(rs.getString("category"))
                        .subCategoryId(nullableLong(rs, "sub_category_id"))
                        .subCategory(rs.getString("sub_category"))
                        .label(HealthLabel.valueOf(rs.getString("label")))
                        .spent(rs.getBigDecimal("spent"))
                        .previous(rs.getBigDecimal("previous"))
                        .transactionCount(rs.getLong("n"))
                        .build())
                .list();
    }

    private static HealthLabelResponse label(ResultSet rs, int n) throws SQLException {
        return HealthLabelResponse.builder()
                .categoryId(rs.getLong("category_id"))
                .category(rs.getString("category"))
                .subCategoryId(rs.getLong("sub_category_id"))
                .subCategory(rs.getString("sub_category"))
                .defaultLabel(HealthLabel.valueOf(rs.getString("default_label")))
                .label(HealthLabel.valueOf(rs.getString("label")))
                .custom(rs.getBoolean("custom"))
                .build();
    }

    private static Long nullableLong(ResultSet rs, String column) throws SQLException {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }
}
