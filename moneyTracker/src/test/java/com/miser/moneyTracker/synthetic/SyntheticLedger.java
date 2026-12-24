package com.miser.moneyTracker.synthetic;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Deterministic, realistic <b>fake</b> financial history for tests, demos and the
 * dev cloud account (never real data). It produces a salaried person's bank
 * account and one credit card with:
 * <ul>
 *   <li>salary on the 1st (with a yearly raise), rent on the 5th, utilities, phone</li>
 *   <li>weekly groceries, dining/delivery with weekend bumps, cabs</li>
 *   <li>subscriptions (Netflix, Spotify), a monthly SIP</li>
 *   <li>card purchases (shopping, entertainment) paid off from the bank each month
 *       (a transfer pair the reconciler should link)</li>
 *   <li>a festive-season (Oct/Nov) shopping spike and occasional refunds</li>
 * </ul>
 * Narrations use merchants the categorizer knows, and the generator keeps
 * ground truth (expected spend per category per month) so tests can check
 * the whole pipeline: upload → parse → categorize → reconcile → series.
 */
public class SyntheticLedger {

    public enum Source { BANK, CARD }

    /**
     * @param category category the app should assign; null for transfers and income
     */
    public record Txn(LocalDate date, String narration, double amount, boolean debit, Source source,
                      String category, boolean transfer) {
        Txn(LocalDate date, String narration, double amount, boolean debit, Source source, String category) {
            this(date, narration, amount, debit, source, category, false);
        }
    }

    private record Merchant(String name, double base) {
    }

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final YearMonth start;
    private final int months;
    private final double monthlySalary;
    private final XorWowRandom random;
    private final List<Txn> transactions;

    public SyntheticLedger(YearMonth start, int months) {
        this(start, months, 42);
    }

    public SyntheticLedger(YearMonth start, int months, long seed) {
        this(start, months, seed, 120_000.0);
    }

    public SyntheticLedger(YearMonth start, int months, long seed, double monthlySalary) {
        this.start = start;
        this.months = months;
        this.monthlySalary = monthlySalary;
        this.random = new XorWowRandom(seed);
        List<Txn> generated = generate();
        generated.sort(Comparator.comparing(Txn::date).thenComparing(Txn::source)); // stable
        this.transactions = List.copyOf(generated);
    }

    public YearMonth start() {
        return start;
    }

    public int months() {
        return months;
    }

    public YearMonth end() {
        return start.plusMonths(months - 1L);
    }

    public List<Txn> transactions() {
        return transactions;
    }

    /** Ground truth: net spend per category per month, transfers excluded. */
    public Map<String, Map<YearMonth, Double>> expectedCategorySpend() {
        Map<String, Map<YearMonth, List<Txn>>> grouped = new LinkedHashMap<>();
        for (Txn t : transactions) {
            if (t.category() == null || t.transfer()) continue;
            grouped.computeIfAbsent(t.category(), k -> new LinkedHashMap<>())
                    .computeIfAbsent(YearMonth.from(t.date()), k -> new ArrayList<>()).add(t);
        }
        Map<String, Map<YearMonth, Double>> out = new LinkedHashMap<>();
        grouped.forEach((category, byMonth) -> {
            Map<YearMonth, Double> sums = new LinkedHashMap<>();
            byMonth.forEach((month, txns) -> {
                double sum = 0.0;
                for (Txn t : txns) sum += t.debit() ? t.amount() : -t.amount();
                sums.put(month, round2(sum));
            });
            out.put(category, sums);
        });
        return out;
    }

    public Map<YearMonth, Double> expectedIncome() {
        Map<YearMonth, Double> sums = new LinkedHashMap<>();
        for (Txn t : transactions) {
            if (t.debit() || t.category() != null || t.transfer()) continue;
            sums.merge(YearMonth.from(t.date()), t.amount(), Double::sum);
        }
        sums.replaceAll((month, sum) -> round2(sum));
        return sums;
    }

    // ------------------------------------------------------------- statements

    /** HDFC-style bank CSV with a running balance. */
    public String bankCsv() {
        return bankCsv(50_000.0);
    }

    public String bankCsv(double openingBalance) {
        StringBuilder sb = new StringBuilder("Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance\n");
        double balance = openingBalance;
        for (Txn t : transactions) {
            if (t.source() != Source.BANK) continue;
            balance += t.debit() ? -t.amount() : t.amount();
            sb.append(DATE.format(t.date())).append(',').append(csv(t.narration())).append(',')
                    .append(t.debit() ? money(t.amount()) : "").append(',')
                    .append(t.debit() ? "" : money(t.amount())).append(',')
                    .append(money(balance)).append('\n');
        }
        return sb.toString();
    }

    /** Card CSV: positive = charge, negative = payment/refund. */
    public String cardCsv() {
        StringBuilder sb = new StringBuilder("Date,Description,Amount\n");
        for (Txn t : transactions) {
            if (t.source() != Source.CARD) continue;
            sb.append(DATE.format(t.date())).append(',').append(csv(t.narration())).append(',')
                    .append(money(t.debit() ? t.amount() : -t.amount())).append('\n');
        }
        return sb.toString();
    }

    // -------------------------------------------------------------- generator

    private List<Txn> generate() {
        List<Txn> out = new ArrayList<>();
        List<Merchant> dining = List.of(new Merchant("UPI SWIGGY ORDER", 420.0), new Merchant("UPI ZOMATO ORDER", 480.0),
                new Merchant("STARBUCKS COFFEE", 350.0));
        List<Merchant> shops = List.of(new Merchant("AMAZON SHOPPING ORDER", 1_800.0), new Merchant("FLIPKART ORDER", 2_200.0),
                new Merchant("MYNTRA FASHION", 1_500.0));
        for (int k = 0; k < months; k++) {
            YearMonth month = start.plusMonths(k);
            int yearsIn = k / 12;
            double salary = round2(monthlySalary * Math.pow(1.08, yearsIn));
            out.add(new Txn(month.atDay(1), "NEFT CR ACME CORP SALARY " + month.getMonth().name().substring(0, 3), salary, false, Source.BANK, null));
            out.add(new Txn(month.atDay(5), "IMPS HOUSE RENT FLAT 402", 32_000.0, true, Source.BANK, "Bills"));
            out.add(new Txn(dayIn(month, 9), "BESCOM ELECTRICITY BILL", jitter(1_800.0, 0.25, seasonal(month, 0.5)), true, Source.BANK, "Bills"));
            out.add(new Txn(dayIn(month, 12), "AIRTEL POSTPAID BILL", 799.0, true, Source.BANK, "Bills"));
            out.add(new Txn(month.atDay(7), "NETFLIX SUBSCRIPTION", 649.0, true, Source.CARD, "Entertainment"));
            out.add(new Txn(month.atDay(15), "SPOTIFY PREMIUM", 119.0, true, Source.CARD, "Entertainment"));
            out.add(new Txn(month.atDay(10), "ZERODHA COIN MUTUAL FUND", 10_000.0, true, Source.BANK, "Investment"));

            // weekly groceries
            for (LocalDate week : weekStarts(month)) {
                out.add(new Txn(coerceIn(week.plusDays(random.nextLong(0, 3)), month), "UPI BIGBASKET ORDER", jitter(2_400.0, 0.3), true, Source.BANK, "Food"));
            }
            // dining / delivery, more on weekends
            for (int day = 1; day <= month.lengthOfMonth(); day++) {
                LocalDate date = month.atDay(day);
                boolean weekend = date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY;
                if (random.nextDouble() < (weekend ? 0.55 : 0.25)) {
                    Merchant m = dining.get(random.nextInt(3));
                    out.add(new Txn(date, m.name(), jitter(m.base(), 0.35), true, Source.BANK, "Food"));
                }
                if (random.nextDouble() < 0.18) {
                    out.add(new Txn(date, "UPI UBER RIDE", jitter(260.0, 0.4), true, Source.BANK, "Commute"));
                }
            }
            // card shopping, with a festive spike in Oct/Nov
            boolean festive = month.getMonthValue() == 10 || month.getMonthValue() == 11;
            int purchases = festive ? 7 : 2 + random.nextInt(3);
            for (int i = 0; i < purchases; i++) {
                Merchant m = shops.get(random.nextInt(3));
                out.add(new Txn(dayIn(month, 3 + random.nextInt(24)), m.name(), jitter(m.base() * (festive ? 1.8 : 1.0), 0.4), true, Source.CARD, "Shopping"));
            }
            if (random.nextDouble() < 0.5) {
                out.add(new Txn(dayIn(month, 20), "BOOKMYSHOW TICKETS", jitter(900.0, 0.3), true, Source.CARD, "Entertainment"));
            }
            // an occasional refund on the card (same category, credit)
            if (random.nextDouble() < 0.3) {
                out.add(new Txn(dayIn(month, 26), "AMAZON REFUND", jitter(700.0, 0.3), false, Source.CARD, "Shopping"));
            }
        }
        // Pay last month's card spend from the bank on the 18th (a transfer pair).
        Map<YearMonth, List<Txn>> cardByMonth = new LinkedHashMap<>();
        for (Txn t : out) {
            if (t.source() == Source.CARD) cardByMonth.computeIfAbsent(YearMonth.from(t.date()), k -> new ArrayList<>()).add(t);
        }
        for (Map.Entry<YearMonth, List<Txn>> e : cardByMonth.entrySet()) {
            double sum = 0.0;
            for (Txn t : e.getValue()) sum += t.debit() ? t.amount() : -t.amount();
            double due = round2(sum);
            LocalDate payDate = e.getKey().plusMonths(1).atDay(18);
            if (YearMonth.from(payDate).isAfter(end()) || due <= 0) continue;
            out.add(new Txn(payDate, "CC PAYMENT HDFC CARD XX4321", due, true, Source.BANK, null, true));
            out.add(new Txn(payDate.plusDays(1), "PAYMENT RECEIVED THANK YOU", due, false, Source.CARD, null, true));
        }
        return out;
    }

    private static List<LocalDate> weekStarts(YearMonth month) {
        List<LocalDate> starts = new ArrayList<>();
        for (int day = 1; day <= month.lengthOfMonth(); day += 7) starts.add(month.atDay(day));
        return starts;
    }

    private static LocalDate dayIn(YearMonth month, int day) {
        return month.atDay(Math.max(1, Math.min(day, month.lengthOfMonth())));
    }

    private static LocalDate coerceIn(LocalDate date, YearMonth month) {
        return YearMonth.from(date).equals(month) ? date : month.atEndOfMonth();
    }

    private static double seasonal(YearMonth month, double summerBoost) {
        return month.getMonthValue() >= 4 && month.getMonthValue() <= 6 ? 1 + summerBoost : 1.0;
    }

    private double jitter(double base, double spread) {
        return jitter(base, spread, 1.0);
    }

    private double jitter(double base, double spread, double factor) {
        return round2(base * factor * (1 + (random.nextDouble() * 2 - 1) * spread));
    }

    public static double round2(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private static String money(double v) {
        return "\"" + String.format(Locale.ENGLISH, "%,.2f", v) + "\"";
    }

    private static String csv(String s) {
        return s.contains(",") ? "\"" + s + "\"" : s;
    }

    /**
     * Writes bank.csv and card.csv for uploading through the app (dev accounts, demos).
     * {@code ./gradlew syntheticStatements -Pmonths=18 -Pseed=7}
     */
    public static void main(String[] args) throws IOException {
        int months = args.length > 0 ? Integer.parseInt(args[0]) : 18;
        long seed = args.length > 1 ? Long.parseLong(args[1]) : 42;
        Path outDir = Path.of(args.length > 2 ? args[2] : "build/synthetic");
        Files.createDirectories(outDir);
        SyntheticLedger ledger = new SyntheticLedger(YearMonth.now().minusMonths(months), months, seed);
        Files.writeString(outDir.resolve("bank.csv"), ledger.bankCsv(), StandardCharsets.UTF_8);
        Files.writeString(outDir.resolve("card.csv"), ledger.cardCsv(), StandardCharsets.UTF_8);
        System.out.println("Wrote " + ledger.transactions().size() + " synthetic transactions (" + ledger.start() + ".."
                + ledger.end() + ") to " + outDir.toAbsolutePath());
    }
}
