package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.model.StoredStatementFile;

import java.util.List;
import java.util.Map;

/**
 * Everything stored for one user, read for the data export and removed on
 * account deletion. Export rows are column name to value, in select order,
 * with JDBC dates and timestamps turned into ISO strings.
 */
public interface UserDataRepository {

    /** Storage keys of the user's statement files (entries may be null). */
    List<String> findStatementFileKeys(long userId);

    /** Deletes the user's financial data and the user row; the rest cascades from users. */
    void deleteAllUserData(long userId);

    List<Map<String, Object>> findProfile(long userId);

    List<Map<String, Object>> findAccounts(long userId);

    List<Map<String, Object>> findCreditCards(long userId);

    List<Map<String, Object>> findStatements(long userId);

    List<Map<String, Object>> findBudgets(long userId);

    List<Map<String, Object>> findGoals(long userId);

    List<Map<String, Object>> findGoalContributions(long userId);

    List<Map<String, Object>> findPayeeRules(long userId);

    List<Map<String, Object>> findUpiIds(long userId);

    /** The user's own healthy / unhealthy labels (only the ones changed from the default). */
    List<Map<String, Object>> findHealthLabels(long userId);

    List<Map<String, Object>> findSuggestionFeedback(long userId);

    List<Map<String, Object>> findTransactions(long userId);

    /** Statements that still have their original file, by id. */
    List<StoredStatementFile> findStatementFiles(long userId);
}
