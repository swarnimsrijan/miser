package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.response.BankResponse;

import java.util.List;

/** The banks and wallet providers users can pick from. */
public interface BankService {

    List<BankResponse> getAll();
}
