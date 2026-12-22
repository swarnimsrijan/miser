package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.response.SpendingHistory;
import com.miser.moneyTracker.service.SpendingSeriesService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/insights/series")
@RequiredArgsConstructor
public class SpendingSeriesController {

    private final SpendingSeriesService spendingSeriesService;

    /** Monthly income, spending and per-category series (model input; also handy for charts). */
    @Operation(operationId = "history")
    @GetMapping
    public SpendingHistory history(@RequestParam(defaultValue = "24") int months) {
        return spendingSeriesService.history(Math.max(1, Math.min(months, 120)));
    }
}
