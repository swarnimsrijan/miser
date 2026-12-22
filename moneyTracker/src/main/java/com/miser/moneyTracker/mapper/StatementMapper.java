package com.miser.moneyTracker.mapper;

import com.miser.moneyTracker.dto.response.StatementResponse;
import com.miser.moneyTracker.model.entity.Statement;

import org.springframework.stereotype.Component;

/** Maps a {@link Statement} entity onto its API response. */
@Component
public class StatementMapper {

    public StatementResponse toResponse(Statement statement, long transactionCount) {
        return StatementResponse.builder()
                .id(statement.getId())
                .statementType(statement.getStatementType())
                .status(statement.getStatus())
                .accountId(statement.getAccount() == null ? null : statement.getAccount().getId())
                .creditCardId(statement.getCreditCard() == null ? null : statement.getCreditCard().getId())
                .fromDate(statement.getFromDate())
                .toDate(statement.getToDate())
                .uploadedAt(statement.getUploadedAt())
                .issuer(statement.getIssuer())
                .parserLayout(statement.getParserLayout())
                .transactionCount(transactionCount)
                .build();
    }
}
