package com.miser.moneyTracker.rules;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CategorizationRulesTest {

    @Test
    void extractsMerchantFromUpiNarration() {
        assertEquals("swiggy",
                CategorizationRules.extractMerchantName("upi-swiggy-swiggy@icici-402935"));
    }

    @Test
    void extractsMerchantFromPosNarration() {
        assertEquals("big bazaar mumbai",
                CategorizationRules.extractMerchantName("pos 411111 big bazaar mumbai"));
    }

    @Test
    void skipsRailKeywordsAndNumbers() {
        assertEquals("john doe",
                CategorizationRules.extractMerchantName("neft/hdfc0001234/john doe/salary"));
    }

    @Test
    void returnsNullForUnusableNarrations() {
        assertNull(CategorizationRules.extractMerchantName("1234567890"));
        assertNull(CategorizationRules.extractMerchantName(""));
        assertNull(CategorizationRules.extractMerchantName(null));
    }

    @Test
    void supplementShopsAreMedicalSupplements() {
        for (String narration : new String[]{"upi-muscleblaze-order", "myprotein india", "healthkart pvt ltd",
                "nutrabay retail", "optimum nutrition store", "oziva wellness"}) {
            var rule = CategorizationRules.firstMatch(narration).orElseThrow();
            assertEquals("Medical", rule.category(), narration);
            assertEquals("Supplements", rule.subCategory(), narration);
        }
    }
}
