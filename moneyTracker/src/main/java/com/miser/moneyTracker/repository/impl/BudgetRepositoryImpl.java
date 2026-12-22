package com.miser.moneyTracker.repository.impl;

import com.miser.moneyTracker.dto.response.BudgetResponse;
import com.miser.moneyTracker.repository.BudgetRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BudgetRepositoryImpl implements BudgetRepository {

    private static final String FIND_ALL =
            "\n" +
            "        select b.category_id, c.name, b.monthly_limit, b.alert_threshold_percent\n" +
            "        from budgets b join categories c on c.id = b.category_id\n" +
            "        where b.user_id = :u order by c.name\n" +
            "        ";

    private static final String CATEGORY_NAME = "select name from categories where id = :id";

    private static final String UPSERT =
            "\n" +
            "            insert into budgets (user_id, category_id, monthly_limit, alert_threshold_percent)\n" +
            "            values (:u, :c, :limit, :pct)\n" +
            "            on conflict (user_id, category_id)\n" +
            "            do update set monthly_limit = excluded.monthly_limit,\n" +
            "                          alert_threshold_percent = excluded.alert_threshold_percent\n" +
            "            ";

    private static final String DELETE = "delete from budgets where user_id = :u and category_id = :c";

    private final JdbcClient jdbc;

    @Override
    public List<BudgetResponse> findAllByUserId(long userId) {
        return jdbc.sql(FIND_ALL).param("u", userId)
                .query((rs, rowNum) -> new BudgetResponse(rs.getLong(1), rs.getString(2), rs.getBigDecimal(3),
                        rs.getInt(4)))
                .list();
    }

    @Override
    public Optional<String> findCategoryName(long categoryId) {
        return jdbc.sql(CATEGORY_NAME).param("id", categoryId).query(String.class).optional();
    }

    @Override
    public void upsert(long userId, long categoryId, BigDecimal monthlyLimit, int alertThresholdPercent) {
        jdbc.sql(UPSERT).param("u", userId).param("c", categoryId).param("limit", monthlyLimit)
                .param("pct", alertThresholdPercent).update();
    }

    @Override
    public int deleteByUserIdAndCategoryId(long userId, long categoryId) {
        return jdbc.sql(DELETE).param("u", userId).param("c", categoryId).update();
    }
}
