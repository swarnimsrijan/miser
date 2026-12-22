package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.response.RecurringPayment;
import com.miser.moneyTracker.dto.response.Tip;
import com.miser.moneyTracker.service.InsightService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/insights")
@RequiredArgsConstructor
public class InsightController {

    private final InsightService insightService;

    /** Subscriptions, EMIs and other regular payments detected from the last 12 months. */
    @Operation(operationId = "recurring")
    @GetMapping("/recurring")
    public List<RecurringPayment> recurring() {
        return insightService.recurring();
    }

    /** Actionable savings tips: budget alerts, spending spikes, subscriptions, savings rate, goals. */
    @Operation(operationId = "tips")
    @GetMapping("/tips")
    public List<Tip> tips() {
        return insightService.tips();
    }
}
