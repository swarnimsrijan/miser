package com.miser.moneyTracker.rules;

import com.miser.moneyTracker.dto.response.RecurringPayment;
import com.miser.moneyTracker.model.DebitRow;
import com.miser.moneyTracker.model.enums.Frequency;
import com.miser.moneyTracker.util.MoneyUtils;
import com.miser.moneyTracker.util.TextUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Detects subscriptions/EMIs/SIPs: the same merchant (or narration) charged at
 * a regular interval with a stable amount.
 */
public final class RecurringDetector {

    private static final Pattern NOISE = Pattern.compile("[^A-Z ]");
    private static final Set<String> STOP_WORDS = Set.of("UPI", "POS", "NEFT", "IMPS", "ACH", "ECS", "NACH", "DR", "CR",
            "TO", "BY", "THE", "PVT", "LTD", "INDIA", "PAYMENT", "TXN", "REF", "IN", "AND", "FOR");

    private RecurringDetector() {
    }

    public static String key(String merchant, String description) {
        if (merchant != null && !TextUtils.isBlank(merchant)) return TextUtils.trim(merchant);
        if (description == null) return null;
        String[] words = NOISE.matcher(description.toUpperCase(Locale.ROOT)).replaceAll(" ").split(" ", -1);
        List<String> kept = new ArrayList<>();
        for (String word : words) {
            if (word.length() > 2 && !STOP_WORDS.contains(word)) kept.add(word);
        }
        String key = String.join(" ", kept.subList(0, Math.min(3, kept.size())));
        return TextUtils.isBlank(key) ? null : key;
    }

    public static List<RecurringPayment> detect(List<DebitRow> rows, LocalDate asOf) {
        Map<String, List<DebitRow>> byKey = new LinkedHashMap<>();
        for (DebitRow row : rows) {
            byKey.computeIfAbsent(key(row.merchant(), row.description()), k -> new ArrayList<>()).add(row);
        }
        List<RecurringPayment> found = new ArrayList<>();
        byKey.forEach((name, charges) -> {
            if (name == null) return;
            List<DebitRow> sorted = new ArrayList<>(charges);
            sorted.sort(Comparator.comparing(DebitRow::date));
            RecurringPayment payment = analyse(name, sorted, asOf);
            if (payment != null) found.add(payment);
        });
        found.sort(Comparator.comparing(RecurringPayment::monthlyEquivalent).reversed());
        return found;
    }

    private static RecurringPayment analyse(String name, List<DebitRow> charges, LocalDate asOf) {
        // Several charges on one day (split bills) count once.
        Map<LocalDate, BigDecimal> byDay = new LinkedHashMap<>();
        for (DebitRow charge : charges) {
            byDay.merge(charge.date(), BigDecimal.ZERO.add(charge.amount()), BigDecimal::add);
        }
        if (byDay.size() < 3) return null;
        List<LocalDate> days = new ArrayList<>(byDay.keySet());
        List<Double> intervals = new ArrayList<>();
        for (int i = 0; i + 1 < days.size(); i++) {
            intervals.add((double) ChronoUnit.DAYS.between(days.get(i), days.get(i + 1)));
        }
        List<Double> sortedIntervals = new ArrayList<>(intervals);
        sortedIntervals.sort(null);
        double median = sortedIntervals.get(sortedIntervals.size() / 2);
        Frequency frequency = null;
        for (Frequency f : Frequency.values()) {
            if (Math.abs(median - f.days()) <= f.days() * 0.2) {
                frequency = f;
                break;
            }
        }
        if (frequency == null) return null;
        if (coefficientOfVariation(intervals) > 0.35) return null;

        List<Double> amounts = new ArrayList<>();
        for (BigDecimal amount : byDay.values()) amounts.add(amount.doubleValue());
        if (coefficientOfVariation(amounts) > 0.25) return null;
        List<Double> sortedAmounts = new ArrayList<>(amounts);
        sortedAmounts.sort(null);
        BigDecimal typical = MoneyUtils.money(BigDecimal.valueOf(sortedAmounts.get(sortedAmounts.size() / 2)));

        LocalDate last = days.get(days.size() - 1);
        LocalDate next = last.plusDays((long) frequency.days());
        boolean active = ChronoUnit.DAYS.between(next, asOf) <= frequency.days() / 2;
        return RecurringPayment.builder()
                .name(name)
                .category(charges.get(charges.size() - 1).category())
                .frequency(frequency)
                .typicalAmount(typical)
                .monthlyEquivalent(MoneyUtils.money(
                        typical.multiply(BigDecimal.valueOf(Frequency.MONTHLY.days() / frequency.days()))))
                .occurrences(byDay.size())
                .lastDate(last)
                .nextExpectedDate(next)
                .active(active)
                .build();
    }

    private static double coefficientOfVariation(List<Double> values) {
        double mean = average(values);
        if (mean == 0.0) return 0.0;
        double squares = 0.0;
        for (double v : values) squares += (v - mean) * (v - mean);
        double variance = squares / values.size();
        return Math.sqrt(variance) / mean;
    }

    private static double average(List<Double> values) {
        double sum = 0.0;
        for (double v : values) sum += v;
        return values.isEmpty() ? Double.NaN : sum / values.size();
    }
}
