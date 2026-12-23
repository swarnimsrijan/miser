package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.audit.Audited;
import com.miser.moneyTracker.dto.request.UpiIdRequest;
import com.miser.moneyTracker.dto.response.UpiIdResponse;
import com.miser.moneyTracker.exception.ResourceNotFoundException;
import com.miser.moneyTracker.repository.UpiIdRepository;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.UpiIdService;
import com.miser.moneyTracker.util.TextUtils;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UpiIdServiceImpl implements UpiIdService {

    private final UpiIdRepository repository;
    private final CurrentUserService currentUser;

    @Transactional(readOnly = true)
    @Override
    public List<UpiIdResponse> list() {
        return repository.findAllByUserId(currentUser.getCurrentUserId());
    }

    @Audited("upi.create")
    @Transactional
    @Override
    public UpiIdResponse create(UpiIdRequest request) {
        long userId = currentUser.getCurrentUserId();
        requireOwnedSource(userId, request);
        long id;
        try {
            id = repository.insert(userId, handle(request), app(request), request.getAccountId(), request.getCreditCardId());
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already added this UPI ID");
        }
        return repository.findByIdAndUserId(id, userId);
    }

    @Audited("upi.update")
    @Transactional
    @Override
    public UpiIdResponse update(long id, UpiIdRequest request) {
        long userId = currentUser.getCurrentUserId();
        requireOwnedSource(userId, request);
        int n;
        try {
            n = repository.update(userId, id, handle(request), app(request), request.getAccountId(), request.getCreditCardId());
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already added this UPI ID");
        }
        if (n == 0) throw new ResourceNotFoundException("UPI ID not found");
        return repository.findByIdAndUserId(id, userId);
    }

    /** The one account or card the UPI ID pays from, checked to be the user's own. */
    private void requireOwnedSource(long userId, UpiIdRequest request) {
        if ((request.getAccountId() == null) == (request.getCreditCardId() == null)) {
            throw new IllegalArgumentException("Link the UPI ID to exactly one account or card");
        }
        boolean owns = request.getAccountId() != null
                ? repository.accountOwned(userId, request.getAccountId())
                : repository.creditCardOwned(userId, request.getCreditCardId());
        if (!owns) throw new ResourceNotFoundException(request.getAccountId() != null ? "Account not found" : "Card not found");
    }

    @Audited("upi.delete")
    @Transactional
    @Override
    public void delete(long id) {
        int n = repository.delete(currentUser.getCurrentUserId(), id);
        if (n == 0) throw new ResourceNotFoundException("UPI ID not found");
    }

    private static String handle(UpiIdRequest request) {
        return TextUtils.trim(request.getHandle()).toLowerCase(Locale.ENGLISH);
    }

    private static String app(UpiIdRequest request) {
        return TextUtils.trimToNull(request.getApp());
    }
}
