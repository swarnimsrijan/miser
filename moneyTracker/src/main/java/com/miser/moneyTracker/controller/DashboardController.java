package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.response.DashboardResponses;
import com.miser.moneyTracker.service.DashboardService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(operationId = "summary")
    @GetMapping("/summary")
    public DashboardResponses.Summary summary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return dashboardService.getSummary(from, to);
    }

    @GetMapping("/category")
    public List<DashboardResponses.CategorySpend> byCategory(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return dashboardService.getByCategory(from, to);
    }

    @GetMapping("/monthly")
    public List<DashboardResponses.MonthlyFlow> monthly(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return dashboardService.getMonthly(from, to);
    }

    @GetMapping("/merchant")
    public List<DashboardResponses.MerchantSpend> byMerchant(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "10") int limit) {
        return dashboardService.getByMerchant(from, to, limit);
    }

    @GetMapping("/networth")
    public DashboardResponses.Networth networth() {
        return dashboardService.getNetworth();
    }

    @GetMapping("/cashflow")
    public DashboardResponses.Cashflow cashflow(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return dashboardService.getCashflow(from, to);
    }
}
