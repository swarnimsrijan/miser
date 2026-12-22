package com.miser.moneyTracker.dto.response;

import com.miser.moneyTracker.model.enums.FeedbackAction;

import lombok.Builder;

@Builder
public record FeedbackResponse(String key, FeedbackAction action) {
}
