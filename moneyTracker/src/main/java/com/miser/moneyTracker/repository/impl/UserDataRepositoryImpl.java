package com.miser.moneyTracker.repository.impl;

import com.miser.moneyTracker.model.StoredStatementFile;
import com.miser.moneyTracker.repository.UserDataRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class UserDataRepositoryImpl implements UserDataRepository {

    private static final String STATEMENT_FILE_KEYS = "select file_url from statements where user_id = :u";

    private static final List<String> DELETE_USER_DATA = List.of(
            "delete from transactions where user_id = :u",
            "delete from statements where user_id = :u",
            "delete from accounts where user_id = :u",
            "delete from credit_cards where user_id = :u",
            // budgets, savings_goals, goal_contributions, suggestion_feedback, payee_rules, upi_ids and user_health_labels cascade from users
            "delete from users where id = :u");

    private static final String PROFILE =
            "select id, email, name, created_at from users where id = :u";

    private static final String ACCOUNTS =
            "select a.id, b.name as bank, a.nickname, a.account_number_masked, a.account_type, a.currency,\n" +
            "                          a.status, a.created_at\n" +
            "                   from accounts a join banks b on b.id = a.bank_id where a.user_id = :u order by a.id";

    private static final String CREDIT_CARDS =
            "select c.id, b.name as bank, c.card_name, c.masked_number, c.credit_limit, c.billing_date,\n" +
            "                          c.due_date, c.currency, c.status, c.created_at\n" +
            "                   from credit_cards c join banks b on b.id = c.bank_id where c.user_id = :u order by c.id";

    private static final String STATEMENTS =
            "select id, account_id, credit_card_id, statement_type, status, issuer, parser_layout,\n" +
            "                          from_date, to_date, uploaded_at\n" +
            "                   from statements where user_id = :u order by id";

    private static final String BUDGETS =
            "select c.name as category, b.monthly_limit, b.alert_threshold_percent, b.created_at\n" +
            "                   from budgets b join categories c on c.id = b.category_id where b.user_id = :u order by c.name";

    private static final String GOALS =
            "select id, name, target_amount, saved_amount, target_date, priority, status, created_at\n" +
            "                   from savings_goals where user_id = :u order by id";

    private static final String GOAL_CONTRIBUTIONS =
            "select gc.goal_id, gc.amount, gc.note, gc.created_at\n" +
            "                   from goal_contributions gc join savings_goals g on g.id = gc.goal_id\n" +
            "                   where g.user_id = :u order by gc.id";

    private static final String PAYEE_RULES =
            "select r.pattern, c.name as category, sc.name as sub_category, r.brand, r.created_at, r.updated_at\n" +
            "                   from payee_rules r join categories c on c.id = r.category_id\n" +
            "                   left join sub_categories sc on sc.id = r.sub_category_id\n" +
            "                   where r.user_id = :u order by r.pattern";

    private static final String UPI_IDS =
            "select handle, app, account_id, credit_card_id, created_at\n" +
            "                   from upi_ids where user_id = :u order by handle";

    private static final String HEALTH_LABELS = """
            select c.name as category, sc.name as sub_category, h.label, h.updated_at
            from user_health_labels h join sub_categories sc on sc.id = h.sub_category_id
            join categories c on c.id = sc.category_id
            where h.user_id = :u order by c.name, sc.name""";

    private static final String SUGGESTION_FEEDBACK =
            "select suggestion_key, rule, action, updated_at\n" +
            "                   from suggestion_feedback where user_id = :u order by updated_at";

    private static final String TRANSACTIONS =
            "select t.id, t.transaction_date, t.description, m.name as merchant, c.name as category,\n" +
            "                      sc.name as sub_category, t.brand, t.payment_method, t.amount, t.transaction_type, t.balance, t.currency, t.reference,\n" +
            "                      t.is_transfer, t.account_id, t.credit_card_id, t.statement_id\n" +
            "               from transactions t\n" +
            "               left join merchants m on m.id = t.merchant_id\n" +
            "               left join categories c on c.id = t.category_id\n" +
            "               left join sub_categories sc on sc.id = t.sub_category_id\n" +
            "               where t.user_id = :u order by t.transaction_date, t.id";

    private static final String STATEMENT_FILES =
            "select id, file_url from statements where user_id = :u and file_url is not null order by id";

    private final JdbcClient jdbc;

    @Override
    public List<String> findStatementFileKeys(long userId) {
        return jdbc.sql(STATEMENT_FILE_KEYS).param("u", userId).query(String.class).list();
    }

    @Override
    public void deleteAllUserData(long userId) {
        for (String sql : DELETE_USER_DATA) {
            jdbc.sql(sql).param("u", userId).update();
        }
    }

    @Override
    public List<Map<String, Object>> findProfile(long userId) {
        return rows(PROFILE, userId);
    }

    @Override
    public List<Map<String, Object>> findAccounts(long userId) {
        return rows(ACCOUNTS, userId);
    }

    @Override
    public List<Map<String, Object>> findCreditCards(long userId) {
        return rows(CREDIT_CARDS, userId);
    }

    @Override
    public List<Map<String, Object>> findStatements(long userId) {
        return rows(STATEMENTS, userId);
    }

    @Override
    public List<Map<String, Object>> findBudgets(long userId) {
        return rows(BUDGETS, userId);
    }

    @Override
    public List<Map<String, Object>> findGoals(long userId) {
        return rows(GOALS, userId);
    }

    @Override
    public List<Map<String, Object>> findGoalContributions(long userId) {
        return rows(GOAL_CONTRIBUTIONS, userId);
    }

    @Override
    public List<Map<String, Object>> findPayeeRules(long userId) {
        return rows(PAYEE_RULES, userId);
    }

    @Override
    public List<Map<String, Object>> findUpiIds(long userId) {
        return rows(UPI_IDS, userId);
    }

    @Override
    public List<Map<String, Object>> findHealthLabels(long userId) {
        return rows(HEALTH_LABELS, userId);
    }

    @Override
    public List<Map<String, Object>> findSuggestionFeedback(long userId) {
        return rows(SUGGESTION_FEEDBACK, userId);
    }

    @Override
    public List<Map<String, Object>> findTransactions(long userId) {
        return rows(TRANSACTIONS, userId);
    }

    @Override
    public List<StoredStatementFile> findStatementFiles(long userId) {
        return jdbc.sql(STATEMENT_FILES).param("u", userId)
                .query((rs, rowNum) -> new StoredStatementFile(rs.getLong(1), rs.getString(2))).list();
    }

    private List<Map<String, Object>> rows(String sql, long userId) {
        return jdbc.sql(sql).param("u", userId).query().listOfRows().stream()
                .map(UserDataRepositoryImpl::plainRow)
                .toList();
    }

    private static Map<String, Object> plainRow(Map<String, Object> row) {
        Map<String, Object> plain = new LinkedHashMap<>();
        row.forEach((column, value) -> plain.put(column, plain(value)));
        return plain;
    }

    /** JDBC temporal types to ISO strings so JSON and CSV read naturally. */
    private static Object plain(Object value) {
        if (value instanceof Date date) return date.toLocalDate().toString();
        if (value instanceof Timestamp timestamp) return timestamp.toLocalDateTime().toString();
        return value;
    }
}
