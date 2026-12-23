package com.miser.moneyTracker.repository.impl;

import com.miser.moneyTracker.dto.response.UpiIdResponse;
import com.miser.moneyTracker.repository.UpiIdRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class UpiIdRepositoryImpl implements UpiIdRepository {

    private static final String LIST = "select * from upi_ids where user_id = :u order by handle";

    private static final String BY_ID = "select * from upi_ids where id = :id and user_id = :u";

    private static final String INSERT = "\n"
            + "                insert into upi_ids (user_id, handle, app, account_id, credit_card_id)\n"
            + "                values (:u, :h, :a, :acc, :card) returning id\n"
            + "                ";

    private static final String UPDATE = "\n"
            + "                update upi_ids set handle = :h, app = :a, account_id = :acc, credit_card_id = :card\n"
            + "                where id = :id and user_id = :u\n"
            + "                ";

    private static final String DELETE = "delete from upi_ids where id = :id and user_id = :u";

    private static final String ACCOUNT_OWNED = "select count(*) from accounts where id = :id and user_id = :u";

    private static final String CARD_OWNED = "select count(*) from credit_cards where id = :id and user_id = :u";

    private final JdbcClient jdbc;

    @Override
    public List<UpiIdResponse> findAllByUserId(long userId) {
        return jdbc.sql(LIST).param("u", userId).query(UpiIdRepositoryImpl::toResponse).list();
    }

    @Override
    public UpiIdResponse findByIdAndUserId(long id, long userId) {
        return jdbc.sql(BY_ID).param("id", id).param("u", userId).query(UpiIdRepositoryImpl::toResponse).single();
    }

    @Override
    public long insert(long userId, String handle, String app, Long accountId, Long creditCardId) {
        return jdbc.sql(INSERT).param("u", userId).param("h", handle)
                .param("a", app)
                .param("acc", accountId).param("card", creditCardId)
                .query(Long.class).single();
    }

    @Override
    public int update(long userId, long id, String handle, String app, Long accountId, Long creditCardId) {
        return jdbc.sql(UPDATE).param("id", id).param("u", userId)
                .param("h", handle)
                .param("a", app)
                .param("acc", accountId).param("card", creditCardId)
                .update();
    }

    @Override
    public int delete(long userId, long id) {
        return jdbc.sql(DELETE).param("id", id).param("u", userId).update();
    }

    @Override
    public boolean accountOwned(long userId, long accountId) {
        return jdbc.sql(ACCOUNT_OWNED).param("id", accountId).param("u", userId).query(Integer.class).single() > 0;
    }

    @Override
    public boolean creditCardOwned(long userId, long creditCardId) {
        return jdbc.sql(CARD_OWNED).param("id", creditCardId).param("u", userId).query(Integer.class).single() > 0;
    }

    private static UpiIdResponse toResponse(ResultSet rs, int row) throws SQLException {
        Long account = (Long) rs.getObject("account_id");
        Long card = (Long) rs.getObject("credit_card_id");
        return UpiIdResponse.builder()
                .id(rs.getLong("id"))
                .handle(rs.getString("handle"))
                .app(rs.getString("app"))
                .accountId(account)
                .creditCardId(card)
                .sourceKey(account != null ? "ACCOUNT-" + account : "CARD-" + card)
                .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
                .build();
    }
}
