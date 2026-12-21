package com.miser.moneyTracker.parser.pdf;

import com.miser.moneyTracker.parser.ParseUtils;
import com.miser.moneyTracker.parser.RawTransaction;
import com.miser.moneyTracker.parser.StatementKind;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * slice credit card statements. Transactions are not one-per-line: each is
 * <pre>
 *   Merchant name ₹1,234.50
 *   M                          (optional one-letter avatar)
 *   31 May '26 • UPI           (method is optional)
 * </pre>
 * grouped under section headings: "Spends" and "EMIs" are charges,
 * "Refunds &amp; repayments" are credits. The summary block and the glossary
 * use the same "label ₹amount" shape, but are never followed by a date line.
 */
@Component
public class SliceCreditCardLayout implements PdfLayout {

    private static final Pattern AMOUNT_LINE = Pattern.compile("^(.+?)\\s+([+-])?₹\\s?((?:\\d{1,3}(?:,\\d{2,3})+|\\d+)(?:\\.\\d{1,2})?)$");
    private static final Pattern AVATAR = Pattern.compile("^[A-Za-z0-9]$");
    private static final Pattern DATE_LINE = Pattern.compile("^(\\d{1,2}) ([A-Za-z]{3}) ['’](\\d{2})(?:\\s*•\\s*(.+))?$");

    private static final Map<String, String> SECTIONS = Map.of(
            "spends", "DEBIT",
            "emis", "DEBIT",
            "bank transfers", "DEBIT",
            "refunds & repayments", "CREDIT");
    private static final List<String> SECTION_ENDS = List.of(
            "statement summary", "gst details", "monies", "limit details", "glossary");

    private static final Map<String, Month> MONTHS = Stream.of(Month.values()).collect(Collectors.toMap(
            m -> m.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).toLowerCase(Locale.ENGLISH), m -> m));

    @Override
    public String id() { return "slice-credit-card"; }

    @Override
    public boolean supports(StatementKind kind, String issuer) {
        return kind == StatementKind.CREDIT_CARD && "SLICE".equals(issuer);
    }

    @Override
    public int priority() { return 10; }

    @Override
    public List<RawTransaction> parse(List<String> lines) {
        List<RawTransaction> transactions = new ArrayList<>();
        String type = null;
        String description = null;
        BigDecimal amount = null;
        for (String raw : lines) {
            String line = raw == null ? "" : raw.trim();
            if (line.isEmpty()) continue;
            String heading = line.toLowerCase(Locale.ENGLISH);
            if (heading.equals("glossary")) break; // legal text only from here on
            if (SECTIONS.containsKey(heading)) {
                type = SECTIONS.get(heading);
                description = null;
                continue;
            }
            if (SECTION_ENDS.contains(heading)) {
                type = null;
                description = null;
                continue;
            }
            if (type == null) continue;

            if (description != null) {
                if (AVATAR.matcher(line).matches()) continue;
                Matcher date = DATE_LINE.matcher(line);
                LocalDate when = date.matches() ? toDate(date) : null;
                if (when != null) {
                    transactions.add(RawTransaction.builder()
                            .date(when)
                            .description(description)
                            .amount(amount)
                            .type(type)
                            .paymentMethod(method(date.group(4)))
                            .build());
                    description = null;
                    continue;
                }
                description = null; // not a transaction; this line may start the next one
            }

            Matcher money = AMOUNT_LINE.matcher(line);
            if (money.matches()) {
                BigDecimal value = ParseUtils.parseAmount(money.group(3));
                if (value != null && value.signum() != 0) {
                    description = money.group(1).trim();
                    amount = value.abs();
                }
            }
        }
        return transactions;
    }

    /** slice prints "UPI", "Card" or "Rupay" (RuPay card network); bare dates are fees and EMIs. */
    private static String method(String printed) {
        if (printed == null) return null;
        return printed.trim().equalsIgnoreCase("upi") ? "UPI" : "CARD";
    }

    private static LocalDate toDate(Matcher date) {
        Month month = MONTHS.get(date.group(2).toLowerCase(Locale.ENGLISH));
        if (month == null) return null;
        try {
            return LocalDate.of(2000 + Integer.parseInt(date.group(3)), month, Integer.parseInt(date.group(1)));
        } catch (DateTimeException e) {
            return null;
        }
    }
}
