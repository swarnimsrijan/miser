package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.request.PayeeRuleRequest;
import com.miser.moneyTracker.dto.response.PayeeRulePreview;
import com.miser.moneyTracker.dto.response.PayeeRuleResponse;
import com.miser.moneyTracker.dto.response.PayeeRuleResult;
import com.miser.moneyTracker.service.PayeeRuleService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/payee-rules")
@RequiredArgsConstructor
public class PayeeRuleController {

    private final PayeeRuleService service;

    @Operation(operationId = "listPayeeRules")
    @GetMapping
    public List<PayeeRuleResponse> list() {
        return service.list();
    }

    /** How many of the user's transactions a rule for this transaction's payee would recategorize. */
    @Operation(operationId = "previewPayeeRule")
    @GetMapping("/preview")
    public PayeeRulePreview preview(@RequestParam Long transactionId, @RequestParam(required = false) String pattern) {
        return service.preview(transactionId, pattern);
    }

    /** Saves (or replaces) the rule for a payee and recategorizes all its transactions. */
    @Operation(operationId = "savePayeeRule")
    @PostMapping
    public PayeeRuleResult save(@Valid @RequestBody PayeeRuleRequest request) {
        return service.save(request);
    }

    @Operation(operationId = "deletePayeeRule")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
