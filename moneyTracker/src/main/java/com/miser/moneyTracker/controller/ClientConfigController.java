package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.response.ClientConfig;
import com.miser.moneyTracker.service.ClientVersionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/app/config")
@SecurityRequirements // public: no token needed
@RequiredArgsConstructor
public class ClientConfigController {

    private final ClientVersionService clientVersionService;

    /** Public: minimum supported and latest app versions plus store links. */
    @Operation(operationId = "config")
    @GetMapping
    public ClientConfig config() {
        return clientVersionService.config();
    }
}
