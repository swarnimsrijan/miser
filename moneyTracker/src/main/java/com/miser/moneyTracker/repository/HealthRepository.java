package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.dto.response.HealthLabelResponse;
import com.miser.moneyTracker.model.HealthSpendRow;
import com.miser.moneyTracker.model.enums.HealthLabel;

import java.time.LocalDate;
import java.util.List;

/** Health labels (defaults and a user's overrides) and spending grouped by them. */
public interface HealthRepository {

    /** Every sub-category with its default and effective label for the user. */
    List<HealthLabelResponse> findLabels(long userId);

    /** The label for one sub-category, or null when it doesn't exist. */
    HealthLabelResponse findLabel(long userId, long subCategoryId);

    void saveLabel(long userId, long subCategoryId, HealthLabel label);

    /** Removes the user's override; returns the number of rows removed. */
    int deleteLabel(long userId, long subCategoryId);

    /** The user's spending (debits, not transfers) per filing place in both spans, with effective labels. */
    List<HealthSpendRow> spending(long userId, LocalDate from, LocalDate to, LocalDate previousFrom, LocalDate previousTo);
}
