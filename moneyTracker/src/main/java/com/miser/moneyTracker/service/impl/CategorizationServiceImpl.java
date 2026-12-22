package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.model.CategorizationResult;
import com.miser.moneyTracker.model.entity.Category;
import com.miser.moneyTracker.model.entity.Merchant;
import com.miser.moneyTracker.model.entity.SubCategory;
import com.miser.moneyTracker.repository.CategoryRepository;
import com.miser.moneyTracker.repository.MerchantRepository;
import com.miser.moneyTracker.repository.SubCategoryRepository;
import com.miser.moneyTracker.rules.CategorizationRules;
import com.miser.moneyTracker.service.CategorizationService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Implements {@link CategorizationService}. */
@Service
@RequiredArgsConstructor
public class CategorizationServiceImpl implements CategorizationService {

    private final CategoryRepository categoryRepository;
    private final SubCategoryRepository subCategoryRepository;
    private final MerchantRepository merchantRepository;

    private Map<String, Category> categoriesByName;
    private Map<String, SubCategory> subCategoriesByKey;

    @Transactional
    @Override
    public CategorizationResult categorize(String description) {
        loadLookupsIfNeeded();
        String lower = description == null ? "" : description.toLowerCase(Locale.ENGLISH);

        Category category = null;
        SubCategory subCategory = null;
        String matchedKeyword = null;
        var rule = CategorizationRules.firstMatch(lower);
        if (rule.isPresent()) {
            category = categoriesByName.get(rule.get().category().toLowerCase(Locale.ENGLISH));
            if (rule.get().subCategory() != null) {
                subCategory = subCategoriesByKey.get(
                        (rule.get().category() + "/" + rule.get().subCategory()).toLowerCase(Locale.ENGLISH));
            }
            matchedKeyword = rule.get().keyword();
        }
        if (category == null) {
            category = categoriesByName.get("other");
        }

        String merchantName = matchedKeyword != null ? matchedKeyword : CategorizationRules.extractMerchantName(lower);
        Merchant merchant = merchantName == null ? null : getOrCreateMerchant(merchantName);
        return new CategorizationResult(merchant, category, subCategory);
    }

    private Merchant getOrCreateMerchant(String name) {
        String normalized = name.toLowerCase(Locale.ENGLISH).trim();
        return merchantRepository.findByNormalizedName(normalized)
                .orElseGet(() -> merchantRepository.save(Merchant.builder()
                        .name(titleCase(normalized))
                        .normalizedName(normalized)
                        .build()));
    }

    private synchronized void loadLookupsIfNeeded() {
        if (categoriesByName != null) return;
        Map<String, Category> categories = new LinkedHashMap<>();
        for (Category category : categoryRepository.findAll()) {
            categories.put(category.getName().toLowerCase(Locale.ENGLISH), category);
        }
        Map<String, SubCategory> subCategories = new LinkedHashMap<>();
        for (SubCategory subCategory : subCategoryRepository.findAll()) {
            String key = (subCategory.getCategory().getName() + "/" + subCategory.getName())
                    .toLowerCase(Locale.ENGLISH);
            subCategories.put(key, subCategory);
        }
        this.subCategoriesByKey = subCategories;
        this.categoriesByName = categories;
    }

    private static String titleCase(String value) {
        StringBuilder result = new StringBuilder(value.length());
        boolean upperNext = true;
        for (char c : value.toCharArray()) {
            result.append(upperNext && Character.isLetter(c) ? Character.toUpperCase(c) : c);
            upperNext = c == ' ';
        }
        return result.toString();
    }
}
