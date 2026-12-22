package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.response.ReconciliationResult;
import com.miser.moneyTracker.service.ReconciliationService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reconciliation")
@RequiredArgsConstructor
public class ReconciliationController {

    private final ReconciliationService reconciliationService;

    /** Re-runs transfer detection over all of the user's transactions. */
    @Operation(operationId = "run")
    @PostMapping("/run")
    public ReconciliationResult run() {
        return reconciliationService.reconcileCurrentUser();
    }
}
