package com.miser.moneyTracker.parser.pdf;

import com.miser.moneyTracker.parser.RawTransaction;
import com.miser.moneyTracker.parser.StatementKind;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Synthetic text shaped like a slice credit card statement (made-up merchants and amounts). */
class SliceCreditCardLayoutTest {

    private static final List<String> STATEMENT = List.of(
            "Test User's",
            "Credit card statement",
            "X X X X  X X X X  X X X X  1 2 3 4",
            "16 OCT - 15 NOV",
            "₹2,451.50 Repay",
            "Due on 1 Dec",
            "Statement summary",
            "Spends ₹2,409.50",
            "Refunds & repayments ₹40.00",
            "Interest ₹0.00",
            "Surcharge ₹12.00",
            "EMIs ₹70.00",
            "Total amount due ₹2,451.50",
            "Min amount due ₹122.58",
            "Spends",
            "Corner tea stall ₹45",
            "C",
            "14 Nov '26 • UPI",
            "Example Airways ₹2,300.50",
            "12 Nov '26 • Card",
            "Surcharge ₹12.00",
            "12 Nov '26",
            "Spends",
            "Fuel point ₹64",
            "F",
            "20 Oct '26 • Rupay",
            "Refunds & repayments",
            "Corner tea stall ₹40",
            "C",
            "1 Nov '26",
            "EMIs",
            "Phone on EMI ₹70.00",
            "28 Oct '26",
            "GST details",
            "IGST ₹0",
            "monies",
            "Earned 2,409",
            "Glossary",
            "Refunds & repayments",
            "All amounts credited to your credit card balance ₹1",
            "1 Jan '26",
            "contact support through the slice app or the slice credit card MITC.");

    private final SliceCreditCardLayout layout = new SliceCreditCardLayout();

    @Test
    void parsesSpendsRefundsSurchargeAndEmisButNotTheSummaryOrGlossary() {
        List<RawTransaction> txns = layout.parse(STATEMENT);

        assertEquals(6, txns.size());
        assertTxn(txns.get(0), "Corner tea stall", "45", "DEBIT", LocalDate.of(2026, 11, 14));
        assertTxn(txns.get(1), "Example Airways", "2300.50", "DEBIT", LocalDate.of(2026, 11, 12));
        assertTxn(txns.get(2), "Surcharge", "12.00", "DEBIT", LocalDate.of(2026, 11, 12));
        assertTxn(txns.get(3), "Fuel point", "64", "DEBIT", LocalDate.of(2026, 10, 20));
        assertTxn(txns.get(4), "Corner tea stall", "40", "CREDIT", LocalDate.of(2026, 11, 1));
        assertTxn(txns.get(5), "Phone on EMI", "70.00", "DEBIT", LocalDate.of(2026, 10, 28));
        assertEquals("UPI", txns.get(0).getPaymentMethod());
        assertEquals("CARD", txns.get(1).getPaymentMethod());
        assertNull(txns.get(2).getPaymentMethod(), "surcharge: inferred later");
        assertEquals("CARD", txns.get(3).getPaymentMethod(), "Rupay");

        // Debits reconcile with the summary: spends + surcharge + EMIs.
        BigDecimal debits = txns.stream().filter(t -> t.getType().equals("DEBIT"))
                .map(RawTransaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, new BigDecimal("2491.50").compareTo(debits));
    }

    @Test
    void detectedFromTheGlossaryEvenThoughTheHeaderDoesNotNameTheIssuer() {
        assertEquals("SLICE", IssuerDetector.detect(STATEMENT).orElseThrow());
        assertEquals("SLICE", IssuerDetector.fromHint("slice"));
        assertTrue(layout.supports(StatementKind.CREDIT_CARD, "SLICE"));
        assertFalse(layout.supports(StatementKind.BANK_ACCOUNT, "SLICE"));
        assertFalse(layout.supports(StatementKind.CREDIT_CARD, "HDFC"));
    }

    @Test
    void otherLayoutsYieldNothing() {
        assertTrue(layout.parse(List.of(
                "Date Narration Amount",
                "02/04/25 UPI-SWIGGY 450.00",
                "Spends",
                "Not followed by a date ₹10",
                "Another line")).isEmpty());
    }

    private static void assertTxn(RawTransaction t, String description, String amount, String type, LocalDate date) {
        assertEquals(description, t.getDescription());
        assertEquals(0, new BigDecimal(amount).compareTo(t.getAmount()), description);
        assertEquals(type, t.getType(), description);
        assertEquals(date, t.getDate(), description);
    }
}
