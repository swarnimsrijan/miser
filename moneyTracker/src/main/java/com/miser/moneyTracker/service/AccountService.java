package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.request.CreateAccountRequest;
import com.miser.moneyTracker.dto.request.UpdateAccountRequest;
import com.miser.moneyTracker.dto.response.AccountResponse;

import java.util.List;

public interface AccountService {

    AccountResponse create(CreateAccountRequest request);

    /** Edits one of the current user's own accounts. */
    AccountResponse update(Long id, UpdateAccountRequest request);

    List<AccountResponse> getAllForCurrentUser();
}
