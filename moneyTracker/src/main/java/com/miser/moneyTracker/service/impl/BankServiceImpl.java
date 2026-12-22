package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.dto.response.BankResponse;
import com.miser.moneyTracker.mapper.BankMapper;
import com.miser.moneyTracker.repository.BankRepository;
import com.miser.moneyTracker.service.BankService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Implements {@link BankService}. */
@Service
@RequiredArgsConstructor
public class BankServiceImpl implements BankService {

    private final BankRepository bankRepository;
    private final BankMapper bankMapper;

    @Override
    @Transactional(readOnly = true)
    public List<BankResponse> getAll() {
        return bankRepository.findAll().stream().map(bankMapper::toResponse).toList();
    }
}
