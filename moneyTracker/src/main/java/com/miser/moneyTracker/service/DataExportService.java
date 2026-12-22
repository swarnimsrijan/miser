package com.miser.moneyTracker.service;

/**
 * Everything stored about the signed-in user as a ZIP: JSON per entity plus
 * transactions.csv for spreadsheets, and optionally the original statement
 * files. Supports data-portability requests (e.g. India's DPDP Act) and the
 * store privacy disclosures.
 */
public interface DataExportService {

    /** The ZIP archive; {@code includeFiles} adds the original statement files. */
    byte[] export(boolean includeFiles);
}
