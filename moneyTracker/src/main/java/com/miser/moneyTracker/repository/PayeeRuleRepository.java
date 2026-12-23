package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.dto.response.PayeeRuleResponse;
import com.miser.moneyTracker.model.PayeeRuleEntry;
import com.miser.moneyTracker.model.TransactionPayee;

import java.util.List;
import java.util.Optional;

/**
 * The user's payee rules and the transactions they match. A transaction
 * matches when its normalized description contains the pattern at a word
 * start, and none of the {@code excluded} longer names.
 */
public interface PayeeRuleRepository {

    List<PayeeRuleResponse> findAllByUserId(long userId);

    PayeeRuleResponse findByIdAndUserId(long id, long userId);

    /** Inserts or replaces the user's rule for {@code pattern} and returns its id. */
    long upsert(long userId, String pattern, Long categoryId, Long subCategoryId, String brand);

    /** Recategorizes the user's matching transactions; returns how many changed. */
    int recategorizeMatching(long userId, String pattern, List<String> excluded,
                             Long categoryId, Long subCategoryId, String brand);

    int countMatching(long userId, String pattern, List<String> excluded);

    int delete(long userId, long id);

    /** All of the user's rules, for matching an import. */
    List<PayeeRuleEntry> findEntries(long userId);

    /** Patterns of the user's other rules. */
    List<String> findOtherPatterns(long userId, String pattern);

    /** The description and merchant of one of the user's transactions. */
    Optional<TransactionPayee> findTransactionPayee(long userId, long transactionId);
}
