package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.response.ReconciliationResult;

/**
 * Finds money moving between the user's own accounts and cards and marks both
 * legs as transfers:
 * <ul>
 *   <li>bank debit &lt;-&gt; credit-card credit (paying the card bill), within 7 days</li>
 *   <li>bank debit &lt;-&gt; credit on a different own bank account, within 3 days</li>
 * </ul>
 * Amounts must match exactly; each transaction is used at most once and the
 * closest date wins.
 */
public interface ReconciliationService {

    /** Links the user's transfers and returns how many pairs were found. */
    int reconcile(long userId);

    /** Re-runs transfer detection over all of the current user's transactions. */
    ReconciliationResult reconcileCurrentUser();
}
