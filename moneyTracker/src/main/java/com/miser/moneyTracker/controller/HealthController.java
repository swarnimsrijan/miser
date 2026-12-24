package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.request.HealthLabelRequest;
import com.miser.moneyTracker.dto.response.HealthLabelResponse;
import com.miser.moneyTracker.dto.response.HealthSpending;
import com.miser.moneyTracker.service.HealthService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/** Healthy vs unhealthy spending and the per-sub-category labels behind it. */
@RestController
@RequiredArgsConstructor
public class HealthController {

    private final HealthService healthService;

    @Operation(operationId = "listHealthLabels", summary = "Every sub-category's default and effective health label")
    @GetMapping("/api/health-labels")
    public List<HealthLabelResponse> labels() {
        return healthService.labels();
    }

    @Operation(operationId = "setHealthLabel", summary = "Label a sub-category healthy, unhealthy or neutral")
    @PutMapping("/api/health-labels/{subCategoryId}")
    public HealthLabelResponse setLabel(@PathVariable long subCategoryId, @Valid @RequestBody HealthLabelRequest request) {
        return healthService.setLabel(subCategoryId, request.getLabel());
    }

    @Operation(operationId = "resetHealthLabel", summary = "Go back to the default label for a sub-category")
    @DeleteMapping("/api/health-labels/{subCategoryId}")
    public HealthLabelResponse resetLabel(@PathVariable long subCategoryId) {
        return healthService.resetLabel(subCategoryId);
    }

    @Operation(operationId = "healthSpending",
            summary = "Healthy, unhealthy and neutral spending this month so far, against the same span last month")
    @GetMapping("/api/insights/health")
    public HealthSpending spending(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return healthService.spending(date);
    }
}
