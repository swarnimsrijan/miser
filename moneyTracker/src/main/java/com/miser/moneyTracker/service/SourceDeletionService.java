package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.response.SourceUsage;
import com.miser.moneyTracker.model.enums.SourceDeletionKind;

/**
 * Deletes one bank account, wallet or credit card with everything filed under it:
 * its statements (and their stored files), its transactions and its UPI IDs.
 * A transfer matched against one of its transactions on another account stops
 * being a transfer, so that money shows up as spending or income again.
 */
public interface SourceDeletionService {

    /** What deleting the current user's account or card would take with it. */
    SourceUsage usage(SourceDeletionKind kind, long id);

    /** Deletes the current user's account or card and everything filed under it. */
    void delete(SourceDeletionKind kind, long id);
}
