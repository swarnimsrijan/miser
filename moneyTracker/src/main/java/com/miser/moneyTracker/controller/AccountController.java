package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.request.CreateAccountRequest;
import com.miser.moneyTracker.dto.request.UpdateAccountRequest;
import com.miser.moneyTracker.dto.response.AccountResponse;
import com.miser.moneyTracker.service.AccountService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @Operation(operationId = "create_2")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse create(@Valid @RequestBody CreateAccountRequest request) {
        return accountService.create(request);
    }

    @Operation(operationId = "updateAccount")
    @PutMapping("/{id}")
    public AccountResponse update(@PathVariable Long id, @Valid @RequestBody UpdateAccountRequest request) {
        return accountService.update(id, request);
    }

    @Operation(operationId = "getAll_1")
    @GetMapping
    public List<AccountResponse> getAll() {
        return accountService.getAllForCurrentUser();
    }
}
