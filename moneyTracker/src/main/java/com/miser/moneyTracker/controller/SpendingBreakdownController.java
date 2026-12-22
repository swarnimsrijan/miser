package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.response.MonthlyBySource;
import com.miser.moneyTracker.dto.response.SpendingBreakdown;
import com.miser.moneyTracker.service.SpendingBreakdownService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class SpendingBreakdownController {

    private final SpendingBreakdownService service;

    /** Spend by account/card, payment method and category &rsaquo; subcategory &rsaquo; brand (default: this month). */
    @Operation(operationId = "spendingBreakdown")
    @GetMapping("/breakdown")
    public SpendingBreakdown breakdown(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.breakdown(from, to);
    }

    /** Spend per month for the last {@code months} months, split by account and card. */
    @Operation(operationId = "monthlyBySource")
    @GetMapping("/monthly-by-source")
    public MonthlyBySource monthlyBySource(@RequestParam(defaultValue = "12") int months) {
        return service.monthlyBySource(months);
    }
}
