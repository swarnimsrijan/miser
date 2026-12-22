package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.model.TransferLeg;

import java.util.List;

/** Reads and marks transfers between the user's own accounts and cards. */
public interface ReconciliationRepository {

    /** The user's transactions not yet marked as transfers, oldest first. */
    List<TransferLeg> findUnpairedLegs(long userId);

    /** Marks a transaction (already known to be the user's) as a transfer paired with another. */
    void markTransfer(long id, long pairId);
}
