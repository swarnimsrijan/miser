package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.audit.Audited;
import com.miser.moneyTracker.dto.request.PayeeRuleRequest;
import com.miser.moneyTracker.dto.response.PayeeRulePreview;
import com.miser.moneyTracker.dto.response.PayeeRuleResponse;
import com.miser.moneyTracker.dto.response.PayeeRuleResult;
import com.miser.moneyTracker.exception.ResourceNotFoundException;
import com.miser.moneyTracker.model.PayeeOverride;
import com.miser.moneyTracker.model.PayeeRuleEntry;
import com.miser.moneyTracker.model.TransactionPayee;
import com.miser.moneyTracker.model.entity.Category;
import com.miser.moneyTracker.model.entity.SubCategory;
import com.miser.moneyTracker.repository.CategoryRepository;
import com.miser.moneyTracker.repository.PayeeRuleRepository;
import com.miser.moneyTracker.repository.SubCategoryRepository;
import com.miser.moneyTracker.rules.CategorizationRules;
import com.miser.moneyTracker.rules.PayeeText;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.PayeeRuleService;
import com.miser.moneyTracker.util.TextUtils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class PayeeRuleServiceImpl implements PayeeRuleService {

    public static final int MIN_PATTERN = 3;
    public static final int MAX_PATTERN = 120;

    private static final List<String> BUILT_IN =
            CategorizationRules.keywords().stream().map(PayeeText::normalize).toList();

    private final PayeeRuleRepository repository;
    private final CategoryRepository categories;
    private final SubCategoryRepository subCategories;
    private final CurrentUserService currentUser;

    @Transactional(readOnly = true)
    @Override
    public List<PayeeRuleResponse> list() {
        return repository.findAllByUserId(currentUser.getCurrentUserId());
    }

    @Transactional(readOnly = true)
    @Override
    public PayeeRulePreview preview(long transactionId, String pattern) {
        long userId = currentUser.getCurrentUserId();
        String p = resolvePattern(userId, transactionId, pattern);
        return PayeeRulePreview.builder()
                .pattern(p)
                .matchingTransactions(repository.countMatching(userId, p, excluded(userId, p)))
                .build();
    }

    @Audited("payee_rule.save")
    @Transactional
    @Override
    public PayeeRuleResult save(PayeeRuleRequest request) {
        long userId = currentUser.getCurrentUserId();
        String pattern = resolvePattern(userId, request.getTransactionId(), request.getPattern());
        Category category = categories.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        Long subCategoryId = request.getSubCategoryId();
        if (subCategoryId != null) {
            subCategories.findById(subCategoryId).filter(sc -> Objects.equals(sc.getCategory().getId(), category.getId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Sub-category not found under the given category"));
        }
        String brand = TextUtils.trimToNull(request.getBrand());

        long id = repository.upsert(userId, pattern, category.getId(), subCategoryId, brand);
        int updated = repository.recategorizeMatching(userId, pattern, excluded(userId, pattern),
                category.getId(), subCategoryId, brand);

        return PayeeRuleResult.builder().rule(repository.findByIdAndUserId(id, userId)).updatedTransactions(updated).build();
    }

    @Audited("payee_rule.delete")
    @Transactional
    @Override
    public void delete(long id) {
        int deleted = repository.delete(currentUser.getCurrentUserId(), id);
        if (deleted == 0) throw new ResourceNotFoundException("Payee rule not found");
    }

    @Transactional(readOnly = true)
    @Override
    public Function<String, PayeeOverride> matcherFor(long userId) {
        List<PayeeRuleEntry> rules = new ArrayList<>(repository.findEntries(userId));
        rules.sort(Comparator.comparingInt((PayeeRuleEntry rule) -> rule.pattern().length()).reversed());
        if (rules.isEmpty()) return description -> null;

        Set<Long> categoryIds = new LinkedHashSet<>();
        Set<Long> subCategoryIds = new LinkedHashSet<>();
        for (PayeeRuleEntry rule : rules) {
            categoryIds.add(rule.categoryId());
            if (rule.subCategoryId() != null) subCategoryIds.add(rule.subCategoryId());
        }
        Map<Long, Category> categoryById = new HashMap<>();
        for (Category c : categories.findAllById(categoryIds)) categoryById.put(c.getId(), c);
        Map<Long, SubCategory> subById = new HashMap<>();
        for (SubCategory sc : subCategories.findAllById(subCategoryIds)) subById.put(sc.getId(), sc);
        // A rule whose category is gone can't apply; drop it so the next matching rule is used instead.
        rules.removeIf(rule -> !categoryById.containsKey(rule.categoryId()));
        if (rules.isEmpty()) return description -> null;
        Map<String, List<String>> shadowing = new HashMap<>();
        for (PayeeRuleEntry rule : rules) shadowing.put(rule.pattern(), PayeeText.moreSpecific(rule.pattern(), BUILT_IN));

        return description -> {
            String text = PayeeText.normalize(description);
            // Longest first, so a more specific user rule is found before a shorter one.
            PayeeRuleEntry match = rules.stream()
                    .filter(rule -> PayeeText.matches(text, rule.pattern())
                            && shadowing.getOrDefault(rule.pattern(), List.of()).stream()
                                    .noneMatch(name -> PayeeText.matches(text, name)))
                    .findFirst().orElse(null);
            if (match == null) return null;
            Category category = categoryById.get(match.categoryId());
            SubCategory subCategory = match.subCategoryId() == null ? null : subById.get(match.subCategoryId());
            return PayeeOverride.builder().category(category).subCategory(subCategory).brand(match.brand()).build();
        };
    }

    /** The given pattern, or the transaction's payee; it must match that transaction. */
    private String resolvePattern(long userId, long transactionId, String requested) {
        TransactionPayee payee = repository.findTransactionPayee(userId, transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        String description = payee.description();

        String text = PayeeText.normalize(description);
        String pattern;
        if (!TextUtils.isNullOrBlank(requested)) {
            pattern = PayeeText.normalize(requested);
            if (!PayeeText.matches(text, pattern)) {
                throw new IllegalArgumentException("The text to match must appear in this transaction's description");
            }
        } else {
            List<String> candidates = new ArrayList<>();
            candidates.add(payee.merchantName());
            candidates.add(CategorizationRules.extractMerchantName(
                    description == null ? null : description.toLowerCase(Locale.ENGLISH)));
            pattern = candidates.stream()
                    .map(PayeeText::normalize)
                    .filter(candidate -> candidate.length() >= MIN_PATTERN && PayeeText.matches(text, candidate))
                    .findFirst()
                    .orElseGet(() -> TextUtils.trim(TextUtils.take(text, MAX_PATTERN)));
        }
        if (pattern.length() < MIN_PATTERN) {
            throw new IllegalArgumentException("The text to match must be at least " + MIN_PATTERN + " letters");
        }
        return TextUtils.trim(TextUtils.take(pattern, MAX_PATTERN));
    }

    /**
     * Longer names that contain {@code pattern} belong to someone else: "swiggy"
     * must not swallow "swiggy instamart" (a built-in grocery brand) or the
     * user's own more specific rule.
     */
    private List<String> excluded(long userId, String pattern) {
        List<String> names = new ArrayList<>(BUILT_IN);
        repository.findOtherPatterns(userId, pattern).stream().filter(Objects::nonNull).forEach(names::add);
        return PayeeText.moreSpecific(pattern, names);
    }
}
