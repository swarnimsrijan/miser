package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.request.PayeeRuleRequest;
import com.miser.moneyTracker.dto.response.PayeeRulePreview;
import com.miser.moneyTracker.dto.response.PayeeRuleResponse;
import com.miser.moneyTracker.dto.response.PayeeRuleResult;
import com.miser.moneyTracker.model.PayeeOverride;

import java.util.List;
import java.util.function.Function;

/**
 * The user's "this payee is always X" rules. Saving one recategorizes every
 * matching transaction the user already has; imports apply them afterwards,
 * so the same payee paid by UPI, card or another bank lands in one place.
 */
public interface PayeeRuleService {

    List<PayeeRuleResponse> list();

    /** How many of the user's transactions a rule for this transaction's payee would recategorize. */
    PayeeRulePreview preview(long transactionId, String pattern);

    /** Saves (or replaces) the rule for a payee and recategorizes all its transactions. */
    PayeeRuleResult save(PayeeRuleRequest request);

    /** Removes the rule; already-categorized transactions keep their category. */
    void delete(long id);

    /**
     * Loads the user's rules once, for a whole import. The longest matching
     * pattern wins, so "swiggy instamart" beats "swiggy". The function returns
     * null for a description no rule matches.
     */
    Function<String, PayeeOverride> matcherFor(long userId);
}
