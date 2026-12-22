package com.miser.moneyTracker.suggestion.rules;

import com.miser.moneyTracker.dto.response.Suggestion;
import com.miser.moneyTracker.model.SuggestionContext;

import java.util.List;

/** One way to spend less. Rules are pure functions of the context. */
public interface SuggestionRule {

    /** Stable id, used in keys and as a metric tag. */
    String id();

    List<Suggestion> evaluate(SuggestionContext ctx);
}
