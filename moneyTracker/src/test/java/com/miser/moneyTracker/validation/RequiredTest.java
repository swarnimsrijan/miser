package com.miser.moneyTracker.validation;

import com.miser.moneyTracker.dto.request.BudgetRequest;
import com.miser.moneyTracker.dto.request.ContributionRequest;
import com.miser.moneyTracker.dto.request.OneOff;
import com.miser.moneyTracker.dto.request.WhatIfRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Missing required request fields are validation errors (400), not nulls reaching a service. */
class RequiredTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private Set<String> invalid(Object request) {
        return validator.validate(request).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    @Test
    void missingAmountsAreRejected() {
        assertEquals(Set.of("monthlyLimit"), invalid(new BudgetRequest()));
        assertEquals(Set.of("amount"), invalid(new ContributionRequest()));
    }

    @Test
    void explicitNullsForDefaultedFieldsAreRejected() {
        WhatIfRequest request = WhatIfRequest.builder()
                .incomeChangePercent(null)
                .oneOffs(List.of(OneOff.builder().amount(BigDecimal.TEN).build()))
                .build();
        assertEquals(Set.of("incomeChangePercent", "oneOffs[0].month"), invalid(request));
    }

    @Test
    void completeRequestsPass() {
        assertTrue(invalid(BudgetRequest.builder().monthlyLimit(new BigDecimal("500")).build()).isEmpty());
        assertTrue(invalid(WhatIfRequest.builder()
                .oneOffs(List.of(OneOff.builder().month(YearMonth.of(2026, 3)).amount(BigDecimal.ONE).build()))
                .build()).isEmpty());
    }
}
