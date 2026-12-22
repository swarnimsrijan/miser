package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.request.BudgetRequest;
import com.miser.moneyTracker.dto.response.BudgetResponse;
import com.miser.moneyTracker.dto.response.BudgetStatus;
import com.miser.moneyTracker.service.BudgetService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @Operation(operationId = "list_1")
    @GetMapping
    public List<BudgetResponse> list() {
        return budgetService.list();
    }

    /** Create or replace the monthly cap for a category. */
    @Operation(operationId = "upsert")
    @PutMapping("/{categoryId}")
    public BudgetResponse upsert(@PathVariable Long categoryId, @Valid @RequestBody BudgetRequest request) {
        return budgetService.upsert(categoryId, request);
    }

    @Operation(operationId = "delete")
    @DeleteMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long categoryId) {
        budgetService.delete(categoryId);
    }

    /** Spend vs cap per budget for a month (yyyy-MM; default: latest statement month). */
    @Operation(operationId = "status")
    @GetMapping("/status")
    public List<BudgetStatus> status(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return budgetService.status(month);
    }
}
