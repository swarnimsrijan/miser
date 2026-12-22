package com.miser.moneyTracker.repository.impl;

import com.miser.moneyTracker.model.enums.SourceDeletionKind;
import com.miser.moneyTracker.repository.SourceDeletionRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/** Table and column names come only from {@link SourceDeletionKind}, never from a request. */
@Repository
@RequiredArgsConstructor
public class SourceDeletionRepositoryImpl implements SourceDeletionRepository {

    private final JdbcClient jdbc;

    @Override
    public boolean isOwned(long userId, SourceDeletionKind kind, long id) {
        return jdbc.sql("select count(*) from " + kind.getTable() + " where id = :id and user_id = :u")
                .param("id", id).param("u", userId).query(Long.class).single() > 0;
    }

    @Override
    public long countStatements(long userId, SourceDeletionKind kind, long id) {
        return count("statements", userId, kind, id);
    }

    @Override
    public long countTransactions(long userId, SourceDeletionKind kind, long id) {
        return count("transactions", userId, kind, id);
    }

    @Override
    public long countUpiIds(long userId, SourceDeletionKind kind, long id) {
        return count("upi_ids", userId, kind, id);
    }

    private long count(String table, long userId, SourceDeletionKind kind, long id) {
        return jdbc.sql("select count(*) from " + table + " where " + kind.getColumn() + " = :id and user_id = :u")
                .param("id", id).param("u", userId).query(Long.class).single();
    }

    @Override
    public List<String> findStatementFileKeys(long userId, SourceDeletionKind kind, long id) {
        return jdbc.sql("select file_url from statements where " + kind.getColumn()
                        + " = :id and user_id = :u and file_url is not null")
                .params(params(userId, id)).query(String.class).list();
    }

    @Override
    public void deleteWithContents(long userId, SourceDeletionKind kind, long id) {
        Map<String, Object> p = params(userId, id);
        // Partners elsewhere were only "not spending" because of the pair; they count again.
        jdbc.sql("\n"
                        + "                update transactions set is_transfer = false, transfer_pair_id = null\n"
                        + "                where user_id = :u and transfer_pair_id in (select id from transactions where "
                        + kind.getColumn() + " = :id and user_id = :u)\n"
                        + "                ")
                .params(p).update();
        jdbc.sql("delete from transactions where " + kind.getColumn() + " = :id and user_id = :u").params(p).update();
        jdbc.sql("delete from statements where " + kind.getColumn() + " = :id and user_id = :u").params(p).update();
        // upi_ids cascade.
        jdbc.sql("delete from " + kind.getTable() + " where id = :id and user_id = :u").params(p).update();
    }

    private static Map<String, Object> params(long userId, long id) {
        return Map.of("id", id, "u", userId);
    }
}
