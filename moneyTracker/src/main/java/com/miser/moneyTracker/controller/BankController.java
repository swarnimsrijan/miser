package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.response.BankResponse;
import com.miser.moneyTracker.service.BankService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/banks")
@RequiredArgsConstructor
public class BankController {

    private final BankService bankService;

    @Operation(operationId = "getAll_4")
    @GetMapping
    public List<BankResponse> getAll() {
        return bankService.getAll();
    }
}
