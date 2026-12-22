package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.response.SpendingForecast;
import com.miser.moneyTracker.service.SpendingForecastService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/predictions")
@RequiredArgsConstructor
public class PredictionController {

    private final SpendingForecastService spendingForecastService;

    /**
     * Forecast of income, total spending and each category for the next {@code months}
     * months (1–12), with an 80% range and the backtest accuracy of the chosen model.
     */
    @Operation(operationId = "spending")
    @GetMapping("/spending")
    public SpendingForecast spending(@RequestParam(defaultValue = "3") int months) {
        return spendingForecastService.forecast(Math.max(1, Math.min(months, 12)));
    }
}
