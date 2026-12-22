package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.request.UpiIdRequest;
import com.miser.moneyTracker.dto.response.UpiIdResponse;
import com.miser.moneyTracker.service.UpiIdService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/upi-ids")
@RequiredArgsConstructor
public class UpiIdController {

    private final UpiIdService service;

    @Operation(operationId = "listUpiIds")
    @GetMapping
    public List<UpiIdResponse> list() {
        return service.list();
    }

    @Operation(operationId = "createUpiId")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UpiIdResponse create(@Valid @RequestBody UpiIdRequest request) {
        return service.create(request);
    }

    @Operation(operationId = "updateUpiId")
    @PutMapping("/{id}")
    public UpiIdResponse update(@PathVariable Long id, @Valid @RequestBody UpiIdRequest request) {
        return service.update(id, request);
    }

    @Operation(operationId = "deleteUpiId")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
