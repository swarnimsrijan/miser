package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.response.SourceUsage;
import com.miser.moneyTracker.model.enums.SourceDeletionKind;
import com.miser.moneyTracker.service.SourceDeletionService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class SourceDeletionController {

    private final SourceDeletionService service;

    @Operation(operationId = "accountUsage")
    @GetMapping("/api/accounts/{id}/usage")
    public SourceUsage accountUsage(@PathVariable Long id) {
        return service.usage(SourceDeletionKind.ACCOUNT, id);
    }

    @Operation(operationId = "deleteAccount")
    @DeleteMapping("/api/accounts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount(@PathVariable Long id) {
        service.delete(SourceDeletionKind.ACCOUNT, id);
    }

    @Operation(operationId = "creditCardUsage")
    @GetMapping("/api/credit-cards/{id}/usage")
    public SourceUsage cardUsage(@PathVariable Long id) {
        return service.usage(SourceDeletionKind.CARD, id);
    }

    @Operation(operationId = "deleteCreditCard")
    @DeleteMapping("/api/credit-cards/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCard(@PathVariable Long id) {
        service.delete(SourceDeletionKind.CARD, id);
    }
}
