package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.exception.IdentityProviderException;
import com.miser.moneyTracker.service.AccountDeletionService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class AccountDeletionController {

    private final AccountDeletionService deletion;

    /**
     * Permanently deletes the account and all its data (required by the App
     * Store and Play Store for apps with sign-up). Irreversible.
     */
    @Operation(operationId = "deleteMe")
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMe() {
        deletion.deleteCurrentAccount();
    }

    @ExceptionHandler(IdentityProviderException.class)
    public ResponseEntity<Map<String, Object>> identityProviderFailure(IdentityProviderException e) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", 502);
        body.put("code", "IDENTITY_DELETE_FAILED");
        body.put("message", "Your data was not fully deleted. Please try again. (" + e.getMessage() + ")");
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(body);
    }
}
