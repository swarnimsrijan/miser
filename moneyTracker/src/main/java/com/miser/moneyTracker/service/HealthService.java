package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.response.HealthLabelResponse;
import com.miser.moneyTracker.dto.response.HealthSpending;
import com.miser.moneyTracker.model.enums.HealthLabel;

import java.time.LocalDate;
import java.util.List;

/** Healthy vs unhealthy spending: per-sub-category labels and the monthly picture. */
public interface HealthService {

    /** Every sub-category's default and effective label for the current user. */
    List<HealthLabelResponse> labels();

    /** Sets the current user's label for a sub-category. */
    HealthLabelResponse setLabel(long subCategoryId, HealthLabel label);

    /** Goes back to the default label for a sub-category. */
    HealthLabelResponse resetLabel(long subCategoryId);

    /**
     * The month containing {@code date} up to that day (the whole month once it
     * has ended), against the same span of the previous month.
     */
    HealthSpending spending(LocalDate date);
}
