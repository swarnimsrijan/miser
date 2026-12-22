package com.miser.moneyTracker.repository.impl;

import com.miser.moneyTracker.model.TransferLeg;
import com.miser.moneyTracker.repository.ReconciliationRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ReconciliationRepositoryImpl implements ReconciliationRepository {

    private static final String UNPAIRED_LEGS = "\n"
            + "            select id, transaction_date, amount, transaction_type, account_id, credit_card_id\n"
            + "            from transactions where user_id = :userId and not is_transfer\n"
            + "            order by transaction_date, id\n"
            + "            ";

    private static final String MARK_TRANSFER =
            "update transactions set is_transfer = true, transfer_pair_id = :pair where id = :id";

    private final JdbcClient jdbc;

    @Override
    public List<TransferLeg> findUnpairedLegs(long userId) {
        return jdbc.sql(UNPAIRED_LEGS).param("userId", userId).query((rs, row) -> TransferLeg.builder()
                .id(rs.getLong("id"))
                .date(rs.getObject("transaction_date", LocalDate.class))
                .amount(rs.getBigDecimal("amount"))
                .debit("DEBIT".equals(rs.getString("transaction_type")))
                .accountId(rs.getObject("account_id", Long.class))
                .cardId(rs.getObject("credit_card_id", Long.class))
                .build()).list();
    }

    @Override
    public void markTransfer(long id, long pairId) {
        jdbc.sql(MARK_TRANSFER).param("pair", pairId).param("id", id).update();
    }
}
