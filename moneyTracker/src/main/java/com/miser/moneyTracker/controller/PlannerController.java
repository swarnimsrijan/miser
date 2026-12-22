package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.request.WhatIfRequest;
import com.miser.moneyTracker.dto.response.WhatIfResponse;
import com.miser.moneyTracker.service.PlannerService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/planner")
@RequiredArgsConstructor
public class PlannerController {

    private final PlannerService plannerService;

    /** Baseline projection from recent averages. */
    @Operation(operationId = "forecast")
    @GetMapping("/forecast")
    public WhatIfResponse forecast(@RequestParam(defaultValue = "12") int months) {
        return plannerService.whatIf(WhatIfRequest.builder().months(Math.max(1, Math.min(months, 60))).build());
    }

    /** Compare a scenario (income change, category cuts, one-offs) against the baseline. */
    @Operation(operationId = "whatIf")
    @PostMapping("/what-if")
    public WhatIfResponse whatIf(@Valid @RequestBody WhatIfRequest request) {
        return plannerService.whatIf(request);
    }
}
