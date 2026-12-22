package com.miser.moneyTracker.dto.request;

import com.miser.moneyTracker.model.enums.GoalStatus;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
/* Jackson must use the no-args constructor so omitted fields keep their defaults. */
@NoArgsConstructor(onConstructor_ = @JsonCreator)
@AllArgsConstructor
public class UpdateGoalRequest {
    @Size(max = 255) private String name;
    @DecimalMin("0.01") private BigDecimal targetAmount;
    /** New target date; omitted/null keeps the current one (use clearTargetDate to remove it). */
    private LocalDate targetDate;
    /** true removes the target date (an omitted field can't be told apart from null). */
    private boolean clearTargetDate;
    @Min(1) @Max(5) private Integer priority;
    private GoalStatus status;
}
