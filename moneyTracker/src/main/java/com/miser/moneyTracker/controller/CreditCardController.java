package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.request.CreateCreditCardRequest;
import com.miser.moneyTracker.dto.request.UpdateCreditCardRequest;
import com.miser.moneyTracker.dto.response.CreditCardResponse;
import com.miser.moneyTracker.service.CreditCardService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/credit-cards")
@RequiredArgsConstructor
public class CreditCardController {

    private final CreditCardService creditCardService;

    @Operation(operationId = "create_1")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreditCardResponse create(@Valid @RequestBody CreateCreditCardRequest request) {
        return creditCardService.create(request);
    }

    @Operation(operationId = "updateCreditCard")
    @PutMapping("/{id}")
    public CreditCardResponse update(@PathVariable Long id, @Valid @RequestBody UpdateCreditCardRequest request) {
        return creditCardService.update(id, request);
    }

    @Operation(operationId = "getAll")
    @GetMapping
    public List<CreditCardResponse> getAll() {
        return creditCardService.getAllForCurrentUser();
    }
}
