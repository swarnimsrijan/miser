package com.miser.moneyTracker.transaction;

import java.util.regex.Pattern;

/**
 * Infers how a transaction was paid from its narration. Mirrors the backfill
 * in V10__payment_method.sql; parsers that know better set it themselves.
 */
public final class PaymentMethods {

    public static final String UPI = "UPI";
    public static final String CARD = "CARD";
    public static final String BANK_TRANSFER = "BANK_TRANSFER";
    public static final String CASH = "CASH";
    public static final String AUTOPAY = "AUTOPAY";
    public static final String OTHER = "OTHER";

    private static final Pattern UPI_RE = Pattern.compile("(?i)\\bupi\\b");
    private static final Pattern TRANSFER_RE = Pattern.compile("(?i)\\b(neft|imps|rtgs)\\b");
    private static final Pattern CASH_RE = Pattern.compile("(?i)\\b(atm|atw|nwd|cash withdrawal|cash wdl)\\b");
    private static final Pattern AUTOPAY_RE = Pattern.compile("(?i)\\b(nach|ach|ecs|autopay|auto debit|standing instruction)\\b");
    private static final Pattern CARD_RE = Pattern.compile("(?i)\\b(pos|debit card|card)\\b");

    private PaymentMethods() {}

    public static String infer(String description, boolean creditCard) {
        String d = description == null ? "" : description;
        if (UPI_RE.matcher(d).find()) return UPI;
        if (TRANSFER_RE.matcher(d).find()) return BANK_TRANSFER;
        if (CASH_RE.matcher(d).find()) return CASH;
        if (AUTOPAY_RE.matcher(d).find()) return AUTOPAY;
        if (creditCard || CARD_RE.matcher(d).find()) return CARD;
        return OTHER;
    }
}
