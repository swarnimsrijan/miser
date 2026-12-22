package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.model.entity.Bank;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BankRepository extends JpaRepository<Bank, Long> {
}
