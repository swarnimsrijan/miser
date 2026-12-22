package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.request.CreateCreditCardRequest;
import com.miser.moneyTracker.dto.request.UpdateCreditCardRequest;
import com.miser.moneyTracker.dto.response.CreditCardResponse;

import java.util.List;

public interface CreditCardService {

    CreditCardResponse create(CreateCreditCardRequest request);

    /** Edits one of the current user's own cards. */
    CreditCardResponse update(Long id, UpdateCreditCardRequest request);

    List<CreditCardResponse> getAllForCurrentUser();
}
