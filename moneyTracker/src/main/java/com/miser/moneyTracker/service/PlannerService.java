package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.request.WhatIfRequest;
import com.miser.moneyTracker.dto.response.WhatIfResponse;
import com.miser.moneyTracker.model.Baseline;
import com.miser.moneyTracker.model.GoalRow;

import java.time.YearMonth;
import java.util.List;

/**
 * Projects cash flow forward from recent averages and applies "what if"
 * adjustments (income change, category cuts, one-off events), then shows how
 * goal completion dates move.
 */
public interface PlannerService {

    /** The current user's baseline against the scenario in {@code request}, from this month. */
    WhatIfResponse whatIf(WhatIfRequest request);

    WhatIfResponse simulate(Baseline baseline, List<GoalRow> goalRows, WhatIfRequest request, YearMonth start);
}
