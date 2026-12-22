package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.response.MeResponse;
import com.miser.moneyTracker.mapper.UserMapper;
import com.miser.moneyTracker.service.CurrentUserService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

    private final CurrentUserService currentUserService;
    private final UserMapper userMapper;

    /** Current user's profile; also provisions the user on first sign-in. */
    @Operation(operationId = "me")
    @GetMapping
    public MeResponse me() {
        return userMapper.toMeResponse(currentUserService.getCurrentUser());
    }
}
