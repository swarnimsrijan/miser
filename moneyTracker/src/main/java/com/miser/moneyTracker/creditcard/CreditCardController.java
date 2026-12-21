package com.miser.moneyTracker.creditcard;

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

    @GetMapping
    public List<CreditCardResponse> getAll() {
        return creditCardService.getAllForCurrentUser();
    }
}
