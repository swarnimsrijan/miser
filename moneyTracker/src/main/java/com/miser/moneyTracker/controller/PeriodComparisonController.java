package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.response.PeriodComparisonResponse;
import com.miser.moneyTracker.dto.response.Timeline;
import com.miser.moneyTracker.model.enums.ComparePeriod;
import com.miser.moneyTracker.service.PeriodComparisonService;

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
public class PeriodComparisonController {

    private final PeriodComparisonService service;

    /** Week, month or year so far against the same stretch of the previous one, overall and per category. */
    @Operation(operationId = "comparePeriods")
    @GetMapping("/compare")
    public PeriodComparisonResponse compare(
            @RequestParam(defaultValue = "MONTH") ComparePeriod period,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.compare(period, date);
    }

    /** Spend and income between any two dates, in day, week or month steps. */
    @Operation(operationId = "spendingTimeline")
    @GetMapping("/timeline")
    public Timeline timeline(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.timeline(from, to);
    }
}
