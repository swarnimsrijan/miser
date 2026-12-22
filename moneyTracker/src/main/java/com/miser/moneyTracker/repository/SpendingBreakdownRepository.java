package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.dto.response.MethodSpend;
import com.miser.moneyTracker.dto.response.SpendSource;
import com.miser.moneyTracker.model.CategorySpendRow;
import com.miser.moneyTracker.model.MonthSourceCell;
import com.miser.moneyTracker.model.SourceSpend;
import com.miser.moneyTracker.model.SourceUpiHandle;

import java.time.LocalDate;
import java.util.List;

/**
 * One user's money out between two dates (inclusive), sliced for the home
 * screen. Transfers between the user's own accounts are left out.
 */
public interface SpendingBreakdownRepository {

    /** Spend per payment method, biggest first. */
    List<MethodSpend> spendByMethod(long userId, LocalDate from, LocalDate to);

    /** Spend per category, sub-category and brand. */
    List<CategorySpendRow> spendByCategory(long userId, LocalDate from, LocalDate to);

    /** UPI spend per account or card. */
    List<SourceSpend> upiSpendBySource(long userId, LocalDate from, LocalDate to);

    /** The user's UPI IDs, by handle, with the account or card each pays from. */
    List<SourceUpiHandle> findUpiHandles(long userId);

    /** Spend per month and account or card. */
    List<MonthSourceCell> spendByMonthAndSource(long userId, LocalDate from, LocalDate to);

    /** Every account and card of the user with its spend in the period (unsorted). */
    List<SpendSource> sources(long userId, LocalDate from, LocalDate to);
}
