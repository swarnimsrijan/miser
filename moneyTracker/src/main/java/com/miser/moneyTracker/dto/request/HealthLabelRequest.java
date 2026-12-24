package com.miser.moneyTracker.dto.request;

import com.miser.moneyTracker.model.enums.HealthLabel;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthLabelRequest {
    @NotNull private HealthLabel label;
}
