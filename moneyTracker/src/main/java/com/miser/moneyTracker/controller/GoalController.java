package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.request.ContributionRequest;
import com.miser.moneyTracker.dto.request.CreateGoalRequest;
import com.miser.moneyTracker.dto.request.UpdateGoalRequest;
import com.miser.moneyTracker.dto.response.GoalResponse;
import com.miser.moneyTracker.service.GoalService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalService goalService;

    @Operation(operationId = "list")
    @GetMapping
    public List<GoalResponse> list() {
        return goalService.list();
    }

    @Operation(operationId = "create")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GoalResponse create(@Valid @RequestBody CreateGoalRequest request) {
        return goalService.create(request);
    }

    @Operation(operationId = "update")
    @PatchMapping("/{id}")
    public GoalResponse update(@PathVariable Long id, @Valid @RequestBody UpdateGoalRequest request) {
        return goalService.update(id, request);
    }

    @Operation(operationId = "contribute")
    @PostMapping("/{id}/contributions")
    public GoalResponse contribute(@PathVariable Long id, @Valid @RequestBody ContributionRequest request) {
        return goalService.contribute(id, request);
    }

    @Operation(operationId = "delete_1")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        goalService.delete(id);
    }
}
