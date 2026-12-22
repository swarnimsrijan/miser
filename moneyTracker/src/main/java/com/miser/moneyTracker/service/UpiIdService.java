package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.request.UpiIdRequest;
import com.miser.moneyTracker.dto.response.UpiIdResponse;

import java.util.List;

/** The current user's UPI IDs. Each pays from one bank account, wallet or (RuPay) credit card. */
public interface UpiIdService {

    List<UpiIdResponse> list();

    UpiIdResponse create(UpiIdRequest request);

    UpiIdResponse update(long id, UpiIdRequest request);

    void delete(long id);
}
