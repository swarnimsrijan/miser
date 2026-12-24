package com.miser.moneyTracker.dashboard;

import com.miser.moneyTracker.TestJwtConfiguration;
import com.miser.moneyTracker.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Home-screen breakdown over the real pipeline (made-up statements): spend
 * per account/card, per payment method, category › subcategory and month by
 * month per source. Transfers and other users' data are left out.
 */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.upload-dir=${java.io.tmpdir}/moneytracker-test-uploads")
class SpendingBreakdownE2ETest {

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper json;

    private final YearMonth thisMonth = YearMonth.now();
    private final YearMonth lastMonth = thisMonth.minusMonths(1);

    private static String d(YearMonth ym, int day) {
        return ym.atDay(day).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    @Test
    @DisplayName("spend is broken down by source, method, category tree and month")
    void spendIsBrokenDownBySourceMethodCategoryTreeAndMonth() {
        String token = TestJwtConfiguration.token("kc-home", "home@test.com", "Home");
        String other = TestJwtConfiguration.token("kc-home-2", "home2@test.com", "Other");
        long[] mine = setUp(token);
        long accountId = mine[0];
        long cardId = mine[1];
        upload(token, "accountId", accountId, "bank.csv", """
                Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
                %s,UPI-SWIGGY-swiggy@okbank-1,300.00,,9700.00
                %s,NEFT-LANDLORD RENT,1000.00,,8700.00
                %s,ATM CASH WITHDRAWAL,500.00,,8200.00
                %s,SALARY ACME,,50000.00,58200.00
                %s,UPI-ZOMATO-zomato@okbank-2,200.00,,10000.00"""
                .formatted(d(thisMonth, 1), d(thisMonth, 1), d(thisMonth, 1), d(thisMonth, 1), d(lastMonth, 3)));
        upload(token, "creditCardId", cardId, "card.csv", """
                Date,Description,Amount
                %s,AMAZON PAY INDIA,700.00
                %s,UBER RIDES,150.00"""
                .formatted(d(thisMonth, 1), d(lastMonth, 5)));
        long otherAccount = setUp(other)[0];
        upload(other, "accountId", otherAccount, "bank.csv",
                "Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance\n" + d(thisMonth, 1) + ",UPI-SWIGGY-x@okbank-9,999.00,,1.00");

        // Marked as a transfer between own accounts: it leaves every total.
        JsonNode rent = transactions(token).stream().filter(t -> t.get("description").asText().contains("RENT")).findFirst().orElseThrow();
        call(token, HttpMethod.PATCH, "/api/transactions/" + rent.get("id").asLong() + "/transfer", Map.of("transfer", true));

        LocalDate from = thisMonth.atDay(1);
        LocalDate to = thisMonth.atEndOfMonth();
        JsonNode b = json(call(token, HttpMethod.GET, "/api/dashboard/breakdown?from=" + from + "&to=" + to));
        assertMoney("1500.00", b.get("totalSpent"), "total");

        Map<String, JsonNode> sources = byField(b.get("sources"), "key");
        assertEquals(Set.of("ACCOUNT-" + accountId, "CARD-" + cardId), sources.keySet());
        JsonNode account = sources.get("ACCOUNT-" + accountId);
        assertMoney("800.00", account.get("spent"), "account spend");
        assertMoney("50000.00", account.get("received"), "account received");
        assertEquals("Main", account.get("name").asText());
        assertMoney("700.00", sources.get("CARD-" + cardId).get("spent"), "card spend");

        Map<String, JsonNode> methods = byField(b.get("methods"), "method");
        assertEquals(Set.of("UPI", "CASH", "CARD"), methods.keySet(), methods.keySet().toString());
        assertMoney("300.00", methods.get("UPI").get("spent"), "upi");
        assertMoney("700.00", methods.get("CARD").get("spent"), "card");

        Map<String, JsonNode> categories = byField(b.get("categories"), "category");
        assertEquals("Delivery", categories.get("Food").get("subCategories").get(0).get("subCategory").asText());
        assertMoney("700.00", categories.get("Shopping").get("spent"), "shopping");

        JsonNode m = json(call(token, HttpMethod.GET, "/api/dashboard/monthly-by-source?months=2"));
        List<JsonNode> months = list(m.get("months"));
        assertEquals(List.of(lastMonth.toString(), thisMonth.toString()), months.stream().map(x -> x.get("month").asText()).toList());
        assertMoney("350.00", months.get(0).get("spent"), "last month");
        assertMoney("1500.00", months.get(1).get("spent"), "this month");
        assertEquals(Set.of("ACCOUNT-" + accountId, "CARD-" + cardId),
                list(months.get(0).get("sources")).stream().map(x -> x.get("key").asText()).collect(Collectors.toSet()));
        assertEquals(2, m.get("sources").size());

        // Each transaction says how it was paid.
        Map<String, String> paidBy = new LinkedHashMap<>();
        for (JsonNode t : transactions(token)) paidBy.put(t.get("description").asText(), t.get("paymentMethod").asText());
        assertEquals("UPI", paidBy.get("UPI-ZOMATO-zomato@okbank-2"));
        assertEquals("CASH", paidBy.get("ATM CASH WITHDRAWAL"));
        assertEquals("CARD", paidBy.get("UBER RIDES"));

        assertEquals(HttpStatus.BAD_REQUEST,
                call(token, HttpMethod.GET, "/api/dashboard/monthly-by-source?months=99", null, false).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                call(token, HttpMethod.GET, "/api/dashboard/breakdown?from=" + to + "&to=" + from, null, false).getStatusCode());
    }

    @Test
    @DisplayName("wallets and UPI IDs, several of each, linked to what they pay from")
    void walletsAndUpiIdsSeveralOfEachLinkedToWhatTheyPayFrom() {
        String token = TestJwtConfiguration.token("kc-upi", "upi@test.com", "Upi");
        String other = TestJwtConfiguration.token("kc-upi-2", "upi2@test.com", "Other");
        long[] mine = setUp(token);
        long accountId = mine[0];
        long cardId = mine[1];
        List<JsonNode> banks = list(json(call(token, HttpMethod.GET, "/api/banks")));
        long walletProvider = banks.stream().filter(x -> x.get("kind").asText().equals("WALLET")).findFirst().orElseThrow().get("id").asLong();
        long bankProvider = banks.stream().filter(x -> x.get("kind").asText().equals("BANK")).findFirst().orElseThrow().get("id").asLong();

        // A wallet provider always makes a wallet; a bank can't be a wallet; a wallet can't issue a card.
        JsonNode wallet = json(call(token, HttpMethod.POST, "/api/accounts", Map.of("bankId", walletProvider, "nickname", "Travel wallet",
                "accountType", "SAVINGS", "currency", "INR")));
        assertEquals("WALLET", wallet.get("accountType").asText());
        assertEquals("WALLET", wallet.get("bankKind").asText());
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.POST, "/api/accounts", Map.of("bankId", bankProvider,
                "accountType", "WALLET", "currency", "INR"), false).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.POST, "/api/credit-cards", Map.of("bankId", walletProvider,
                "cardName", "Nope", "currency", "INR"), false).getStatusCode());

        // Two UPI IDs on the bank account, one on the card.
        JsonNode gpay = json(call(token, HttpMethod.POST, "/api/upi-ids", Map.of("handle", "Asha@OKBANK", "app", "Google Pay", "accountId", accountId)));
        assertEquals("asha@okbank", gpay.get("handle").asText());
        assertEquals("ACCOUNT-" + accountId, gpay.get("sourceKey").asText());
        call(token, HttpMethod.POST, "/api/upi-ids", Map.of("handle", "98765@ybl", "app", "PhonePe", "accountId", accountId));
        call(token, HttpMethod.POST, "/api/upi-ids", Map.of("handle", "asha@slc", "app", "slice", "creditCardId", cardId));
        assertEquals(3, json(call(token, HttpMethod.GET, "/api/upi-ids")).size());

        assertEquals(HttpStatus.CONFLICT, call(token, HttpMethod.POST, "/api/upi-ids", Map.of("handle", "asha@okbank", "accountId", accountId), false).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.POST, "/api/upi-ids", Map.of("handle", "not a vpa", "accountId", accountId), false).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.POST, "/api/upi-ids", Map.of("handle", "xy@ybl", "accountId", accountId, "creditCardId", cardId), false).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, call(other, HttpMethod.POST, "/api/upi-ids", Map.of("handle", "xy@ybl", "accountId", accountId), false).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, call(other, HttpMethod.DELETE, "/api/upi-ids/" + gpay.get("id").asLong(), null, false).getStatusCode());
        assertEquals(0, json(call(other, HttpMethod.GET, "/api/upi-ids")).size());

        upload(token, "accountId", accountId, "bank.csv", """
                Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
                %s,UPI-SWIGGY-swiggy@okbank-1,300.00,,9700.00
                %s,UPI-CORNER SHOP-shop@okbank-2,100.00,,9600.00"""
                .formatted(d(thisMonth, 1), d(thisMonth, 1)));
        upload(token, "accountId", wallet.get("id").asLong(), "wallet.csv", """
                Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
                %s,METRO CARD RECHARGE,250.00,,750.00"""
                .formatted(d(thisMonth, 1)));

        JsonNode b = json(call(token, HttpMethod.GET, "/api/dashboard/breakdown?from=" + thisMonth.atDay(1) + "&to=" + thisMonth.atEndOfMonth()));
        Map<String, String> kinds = new LinkedHashMap<>();
        for (JsonNode s : list(b.get("sources"))) kinds.put(s.get("key").asText(), s.get("kind").asText());
        assertEquals(Map.of("ACCOUNT-" + accountId, "BANK", "ACCOUNT-" + wallet.get("id").asLong(), "WALLET", "CARD-" + cardId, "CARD"), kinds);
        Map<String, JsonNode> upi = byField(b.get("upi"), "sourceKey");
        assertMoney("400.00", upi.get("ACCOUNT-" + accountId).get("spent"), "upi from account");
        assertEquals(List.of("98765@ybl", "asha@okbank"),
                list(upi.get("ACCOUNT-" + accountId).get("upiIds")).stream().map(x -> x.get("handle").asText()).toList());
        assertMoney("0", upi.get("CARD-" + cardId).get("spent"), "card has a UPI ID but no UPI spend yet");

        assertEquals(HttpStatus.NO_CONTENT, call(token, HttpMethod.DELETE, "/api/upi-ids/" + gpay.get("id").asLong()).getStatusCode());
        assertEquals(2, json(call(token, HttpMethod.GET, "/api/upi-ids")).size());
    }

    private static void assertMoney(String expected, JsonNode actual, String what) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual.decimalValue()), what + ": " + actual);
    }

    /** Account id and card id. */
    private long[] setUp(String token) {
        long bankId = json(call(token, HttpMethod.GET, "/api/banks")).get(0).get("id").asLong();
        long accountId = json(call(token, HttpMethod.POST, "/api/accounts", Map.of("bankId", bankId, "nickname", "Main",
                "accountType", "SAVINGS", "currency", "INR"))).get("id").asLong();
        long cardId = json(call(token, HttpMethod.POST, "/api/credit-cards", Map.of("bankId", bankId, "cardName", "Card",
                "currency", "INR"))).get("id").asLong();
        return new long[]{accountId, cardId};
    }

    private List<JsonNode> transactions(String token) {
        return list(json(call(token, HttpMethod.GET, "/api/transactions?size=200")).get("content"));
    }

    private void upload(String token, String field, long id, String name, String csv) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(csv.getBytes(StandardCharsets.UTF_8)) {
            @Override public String getFilename() { return name; }
        });
        body.add(field, String.valueOf(id));
        HttpHeaders headers = auth(token);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        ResponseEntity<String> r = rest.exchange("/api/statements/upload", HttpMethod.POST, new HttpEntity<>(body, headers), String.class);
        assertTrue(r.getStatusCode().is2xxSuccessful(), "upload " + name + " -> " + r.getStatusCode() + " " + r.getBody());
    }

    private ResponseEntity<String> call(String token, HttpMethod method, String url) {
        return call(token, method, url, null, true);
    }

    private ResponseEntity<String> call(String token, HttpMethod method, String url, Object body) {
        return call(token, method, url, body, true);
    }

    private ResponseEntity<String> call(String token, HttpMethod method, String url, Object body, boolean check) {
        HttpHeaders headers = auth(token);
        if (body != null) headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> r = rest.exchange(url, method, new HttpEntity<>(body, headers), String.class);
        if (check) assertTrue(r.getStatusCode().is2xxSuccessful(), method + " " + url + " -> " + r.getStatusCode() + " " + r.getBody());
        return r;
    }

    private JsonNode json(ResponseEntity<String> response) {
        return json.readTree(response.getBody());
    }

    private static HttpHeaders auth(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }

    /** Like Kotlin's {@code associateBy}: the last element with a key wins. */
    private static Map<String, JsonNode> byField(JsonNode array, String field) {
        Map<String, JsonNode> out = new LinkedHashMap<>();
        for (JsonNode n : list(array)) out.put(n.get(field).asText(), n);
        return out;
    }

    private static List<JsonNode> list(JsonNode node) {
        return IntStream.range(0, node.size()).mapToObj(node::get).toList();
    }
}
