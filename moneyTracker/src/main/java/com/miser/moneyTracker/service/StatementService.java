package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.response.StatementResponse;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface StatementService {

    /**
     * Full pipeline: dedupe by checksum, store the file, extract raw
     * transactions with the format-specific extractor, auto-categorize and
     * persist them. The statement ends up PARSED or FAILED, never lost.
     */
    StatementResponse upload(MultipartFile file, Long accountId, Long creditCardId);

    /**
     * @param password optional password for encrypted PDF/XLSX statements. Used
     *                 only in memory to open the file; never logged or stored.
     */
    StatementResponse upload(MultipartFile file, Long accountId, Long creditCardId,
                                    String password);

    List<StatementResponse> getAllForCurrentUser();

    /** Deletes a statement, its transactions and the stored file. */
    void delete(Long statementId);
}
