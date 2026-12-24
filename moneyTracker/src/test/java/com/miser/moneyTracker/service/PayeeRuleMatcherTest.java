package com.miser.moneyTracker.service;

import com.miser.moneyTracker.model.PayeeOverride;
import com.miser.moneyTracker.model.PayeeRuleEntry;
import com.miser.moneyTracker.model.entity.Category;
import com.miser.moneyTracker.repository.CategoryRepository;
import com.miser.moneyTracker.repository.PayeeRuleRepository;
import com.miser.moneyTracker.repository.SubCategoryRepository;
import com.miser.moneyTracker.service.impl.PayeeRuleServiceImpl;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Matching saved payee rules against an import's descriptions (made-up payees). */
class PayeeRuleMatcherTest {

    private static final long USER = 7L;
    private final PayeeRuleRepository rules = mock(PayeeRuleRepository.class);
    private final CategoryRepository categories = mock(CategoryRepository.class);
    private final SubCategoryRepository subCategories = mock(SubCategoryRepository.class);
    private final PayeeRuleServiceImpl service =
            new PayeeRuleServiceImpl(rules, categories, subCategories, mock(CurrentUserService.class));

    private Function<String, PayeeOverride> matcher(List<PayeeRuleEntry> entries, Category... existing) {
        when(rules.findEntries(USER)).thenReturn(entries);
        when(categories.findAllById(any())).thenReturn(List.of(existing));
        when(subCategories.findAllById(any())).thenReturn(List.of());
        return service.matcherFor(USER);
    }

    @Test
    void theLongestMatchingRuleWins() {
        Category food = Category.builder().id(1L).name("Food").build();
        Category shopping = Category.builder().id(2L).name("Shopping").build();
        var match = matcher(List.of(
                PayeeRuleEntry.builder().pattern("acme").categoryId(2L).build(),
                PayeeRuleEntry.builder().pattern("acme foodtech").categoryId(1L).build()), food, shopping);

        assertThat(match.apply("UPI-ACME FOODTECH PVT-111").category().getName()).isEqualTo("Food");
        assertThat(match.apply("ACME STORES").category().getName()).isEqualTo("Shopping");
        assertThat(match.apply("CORNER STALL")).isNull();
    }

    @Test
    void aRuleWhoseCategoryIsGoneFallsThroughToTheNextMatchingRule() {
        Category shopping = Category.builder().id(2L).name("Shopping").build();
        var match = matcher(List.of(
                PayeeRuleEntry.builder().pattern("acme").categoryId(2L).build(),
                PayeeRuleEntry.builder().pattern("acme foodtech").categoryId(99L).build()), shopping);

        assertThat(match.apply("UPI-ACME FOODTECH PVT-111").category().getName()).isEqualTo("Shopping");
    }

    @Test
    void noUsableRulesMatchNothing() {
        var match = matcher(List.of(PayeeRuleEntry.builder().pattern("acme").categoryId(99L).build()));

        assertThat(match.apply("ACME FOODTECH")).isNull();
    }
}
