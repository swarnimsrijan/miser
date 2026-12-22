package com.miser.moneyTracker.dto.request;

import com.miser.moneyTracker.model.enums.FeedbackAction;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackRequest {
    @NotNull private FeedbackAction action;
}
