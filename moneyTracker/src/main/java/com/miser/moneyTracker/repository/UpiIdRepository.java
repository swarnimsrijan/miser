package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.dto.response.UpiIdResponse;

import java.util.List;

/** The user's UPI IDs. Every write is scoped by the user id. */
public interface UpiIdRepository {

    List<UpiIdResponse> findAllByUserId(long userId);

    UpiIdResponse findByIdAndUserId(long id, long userId);

    /** Inserts and returns the new id; throws {@code DuplicateKeyException} for a handle the user already has. */
    long insert(long userId, String handle, String app, Long accountId, Long creditCardId);

    /** Returns the number of rows changed (0 when it isn't the user's); may throw {@code DuplicateKeyException}. */
    int update(long userId, long id, String handle, String app, Long accountId, Long creditCardId);

    int delete(long userId, long id);

    boolean accountOwned(long userId, long accountId);

    boolean creditCardOwned(long userId, long creditCardId);
}
