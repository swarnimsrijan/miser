package com.miser.moneyTracker.repository.impl;

import com.miser.moneyTracker.model.GoalRow;
import com.miser.moneyTracker.model.enums.GoalStatus;
import com.miser.moneyTracker.repository.GoalRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class GoalRepositoryImpl implements GoalRepository {

    private static final String FIND_ALL =
            "\n" +
            "        select id, name, target_amount, saved_amount, target_date, priority, status\n" +
            "        from savings_goals where user_id = :u order by priority, created_at\n" +
            "        ";

    private static final String INSERT =
            "\n" +
            "            insert into savings_goals (user_id, name, target_amount, saved_amount, target_date, priority)\n" +
            "            values (:u, :name, :target, :saved, :date, :priority) returning id\n" +
            "            ";

    private static final String UPDATE =
            "\n" +
            "            update savings_goals set name = :name, target_amount = :target, target_date = :date,\n" +
            "                   priority = :priority, status = :status\n" +
            "            where id = :id and user_id = :u\n" +
            "            ";

    private static final String INSERT_CONTRIBUTION =
            "insert into goal_contributions (goal_id, amount, note) values (:g, :a, :n)";

    private static final String UPDATE_SAVED = "update savings_goals set saved_amount = :s, status = :st where id = :id";

    private static final String DELETE = "delete from savings_goals where id = :id and user_id = :u";

    private final JdbcClient jdbc;

    @Override
    public List<GoalRow> findAllByUserId(long userId) {
        return jdbc.sql(FIND_ALL).param("u", userId)
                .query((rs, rowNum) -> new GoalRow(rs.getLong("id"), rs.getString("name"),
                        rs.getBigDecimal("target_amount"), rs.getBigDecimal("saved_amount"),
                        rs.getObject("target_date", LocalDate.class), rs.getInt("priority"),
                        GoalStatus.valueOf(rs.getString("status"))))
                .list();
    }

    @Override
    public long insert(long userId, String name, BigDecimal targetAmount, BigDecimal savedAmount, LocalDate targetDate,
                       int priority) {
        return jdbc.sql(INSERT).param("u", userId).param("name", name).param("target", targetAmount)
                .param("saved", savedAmount).param("date", targetDate)
                .param("priority", priority).query(Long.class).single();
    }

    @Override
    public void update(long id, long userId, String name, BigDecimal targetAmount, LocalDate targetDate, int priority,
                       String status) {
        jdbc.sql(UPDATE).param("name", name)
                .param("target", targetAmount)
                .param("date", targetDate)
                .param("priority", priority)
                .param("status", status)
                .param("id", id).param("u", userId).update();
    }

    @Override
    public void insertContribution(long goalId, BigDecimal amount, String note) {
        jdbc.sql(INSERT_CONTRIBUTION).param("g", goalId).param("a", amount).param("n", note).update();
    }

    @Override
    public void updateSaved(long id, BigDecimal savedAmount, String status) {
        jdbc.sql(UPDATE_SAVED).param("s", savedAmount).param("st", status).param("id", id).update();
    }

    @Override
    public int deleteByIdAndUserId(long id, long userId) {
        return jdbc.sql(DELETE).param("id", id).param("u", userId).update();
    }
}
