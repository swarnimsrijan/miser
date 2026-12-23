package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.audit.Audited;
import com.miser.moneyTracker.dto.response.ReconciliationResult;
import com.miser.moneyTracker.metrics.MiserMetrics;
import com.miser.moneyTracker.model.TransferLeg;
import com.miser.moneyTracker.repository.ReconciliationRepository;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.ReconciliationService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ReconciliationServiceImpl implements ReconciliationService {

    private final ReconciliationRepository repository;
    private final MiserMetrics metrics;
    private final CurrentUserService currentUser;

    @Transactional
    @Override
    public int reconcile(long userId) {
        List<TransferLeg> legs = repository.findUnpairedLegs(userId);

        Map<BigDecimal, List<TransferLeg>> creditsByAmount = new LinkedHashMap<>();
        for (TransferLeg leg : legs) {
            if (!leg.debit()) {
                creditsByAmount.computeIfAbsent(leg.amount().stripTrailingZeros(), k -> new ArrayList<>()).add(leg);
            }
        }
        Set<Long> used = new HashSet<>();
        int pairs = 0;
        for (TransferLeg debit : legs) {
            if (!debit.debit() || debit.accountId() == null) continue;
            TransferLeg match = null;
            long best = Long.MAX_VALUE;
            for (TransferLeg credit : creditsByAmount.getOrDefault(debit.amount().stripTrailingZeros(), List.of())) {
                if (used.contains(credit.id()) || !isCounterpart(debit, credit)) continue;
                long days = Math.abs(ChronoUnit.DAYS.between(debit.date(), credit.date()));
                if (days < best) {
                    best = days;
                    match = credit;
                }
            }
            if (match == null) continue;
            used.add(debit.id());
            used.add(match.id());
            repository.markTransfer(debit.id(), match.id());
            repository.markTransfer(match.id(), debit.id());
            pairs++;
        }
        metrics.reconciliationPairs(pairs);
        return pairs;
    }

    // Transactional itself: the call to reconcile below doesn't go through the proxy.
    @Audited("reconciliation.run")
    @Transactional
    @Override
    public ReconciliationResult reconcileCurrentUser() {
        return ReconciliationResult.builder().linkedPairs(reconcile(currentUser.getCurrentUserId())).build();
    }

    private static boolean isCounterpart(TransferLeg debit, TransferLeg credit) {
        long days = Math.abs(ChronoUnit.DAYS.between(debit.date(), credit.date()));
        if (credit.cardId() != null) return days <= 7;
        if (credit.accountId() != null && !Objects.equals(credit.accountId(), debit.accountId())) return days <= 3;
        return false;
    }
}
