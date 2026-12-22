package com.miser.moneyTracker.service;

import com.miser.moneyTracker.model.CategorizationResult;

/**
 * Rule-based auto-categorization of statement narrations: extracts a merchant
 * from UPI/POS/NEFT-style descriptions and maps well-known keywords onto the
 * seeded categories. Unknown descriptions fall back to "Other" so every
 * transaction lands somewhere the user can re-categorize later.
 */
public interface CategorizationService {

    CategorizationResult categorize(String description);
}
