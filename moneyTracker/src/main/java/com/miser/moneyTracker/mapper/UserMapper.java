package com.miser.moneyTracker.mapper;

import com.miser.moneyTracker.dto.response.MeResponse;
import com.miser.moneyTracker.model.entity.User;

import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public MeResponse toMeResponse(User user) {
        return MeResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .build();
    }
}
