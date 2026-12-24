package com.miser.moneyTracker.account;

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

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Editing the things Accounts & cards lists: a bank account, a wallet, a credit
 * card and a UPI ID can each be corrected after the fact, and one user can never
 * edit another's. Names here are made up.
 */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.upload-dir=${java.io.tmpdir}/moneytracker-test-uploads")
class EditSourcesE2ETest {

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper json;

    @Test
    @DisplayName("accounts, cards and UPI IDs can be edited by their owner only")
    void accountsCardsAndUpiIdsCanBeEditedByTheirOwnerOnly() {
        String token = TestJwtConfiguration.token("kc-edit", "edit@test.com", "Edit");
        String other = TestJwtConfiguration.token("kc-edit-2", "edit2@test.com", "Other");

        List<JsonNode> banks = list(json(call(token, HttpMethod.GET, "/api/banks")));
        List<JsonNode> bankKind = banks.stream().filter(b -> b.get("kind").asText().equals("BANK")).toList();
        long bank = bankKind.getFirst().get("id").asLong();
        long otherBank = bankKind.getLast().get("id").asLong();
        long wallet = banks.stream().filter(b -> b.get("kind").asText().equals("WALLET")).findFirst().orElseThrow().get("id").asLong();

        long accountId = json(call(token, HttpMethod.POST, "/api/accounts", Map.of(
                "bankId", bank, "nickname", "Salry", "accountType", "SAVINGS", "currency", "INR"
        ))).get("id").asLong();
        long cardId = json(call(token, HttpMethod.POST, "/api/credit-cards", Map.of(
                "bankId", bank, "cardName", "Everyday", "currency", "INR"
        ))).get("id").asLong();

        // A typo in the nickname, the wrong bank and the wrong type, all corrected at once.
        JsonNode account = json(call(token, HttpMethod.PUT, "/api/accounts/" + accountId, Map.of(
                "bankId", otherBank, "nickname", "Salary", "accountNumberMasked", "XXXX4321",
                "accountType", "SALARY", "currency", "INR"
        )));
        assertEquals("Salary", account.get("nickname").asText());
        assertEquals("SALARY", account.get("accountType").asText());
        assertEquals("XXXX4321", account.get("accountNumberMasked").asText());
        assertEquals(otherBank, account.get("bankId").asLong());
        assertEquals("ACTIVE", account.get("status").asText(), "status is untouched when not sent");

        JsonNode card = json(call(token, HttpMethod.PUT, "/api/credit-cards/" + cardId, Map.of(
                "bankId", bank, "cardName", "Everyday Rewards", "maskedNumber", "XXXX1111",
                "creditLimit", 150000, "billingDate", 5, "dueDate", 25, "currency", "INR", "status", "closed"
        )));
        assertEquals("Everyday Rewards", card.get("cardName").asText());
        assertEquals(5, card.get("billingDate").asInt());
        assertEquals(25, card.get("dueDate").asInt());
        assertEquals("CLOSED", card.get("status").asText(), "status is normalised");

        // The edit sticks: the list shows the corrected values.
        JsonNode listed = list(json(call(token, HttpMethod.GET, "/api/credit-cards"))).stream()
                .filter(c -> c.get("id").asLong() == cardId).findFirst().orElseThrow();
        assertEquals("Everyday Rewards", listed.get("cardName").asText());

        // A UPI ID can be re-pointed from the account to the card.
        JsonNode created = json(call(token, HttpMethod.POST, "/api/upi-ids", Map.of(
                "handle", "Someone@okbank", "app", "PhonePe", "accountId", accountId
        )));
        assertEquals("someone@okbank", created.get("handle").asText(), "handles are stored lower-case");
        long upiId = created.get("id").asLong();
        JsonNode moved = json(call(token, HttpMethod.PUT, "/api/upi-ids/" + upiId, Map.of(
                "handle", "someone.else@okbank", "app", "CRED", "creditCardId", cardId
        )));
        assertEquals("someone.else@okbank", moved.get("handle").asText());
        assertEquals("CRED", moved.get("app").asText());
        assertEquals("CARD-" + cardId, moved.get("sourceKey").asText());
        JsonNode movedAccount = moved.get("accountId");
        assertNull(movedAccount.isNull() ? null : movedAccount, "no longer paid from the account");

        // A wallet provider can't become a credit card, and a bank can't become a wallet account.
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.PUT, "/api/credit-cards/" + cardId, Map.of(
                "bankId", wallet, "cardName", "Everyday Rewards", "currency", "INR"
        ), false).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.PUT, "/api/accounts/" + accountId, Map.of(
                "bankId", otherBank, "accountType", "WALLET", "currency", "INR"
        ), false).getStatusCode());
        // A wallet provider always makes a wallet, whatever type is sent.
        JsonNode asWallet = json(call(token, HttpMethod.PUT, "/api/accounts/" + accountId, Map.of(
                "bankId", wallet, "nickname", "Wallet", "accountType", "SAVINGS", "currency", "INR"
        )));
        assertEquals("WALLET", asWallet.get("accountType").asText());
        assertEquals("WALLET", asWallet.get("bankKind").asText());

        // Nonsense is refused.
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.PUT, "/api/accounts/" + accountId, Map.of(
                "bankId", wallet, "accountType", "WALLET", "currency", "INR", "status", "sold"
        ), false).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.PUT, "/api/upi-ids/" + upiId, Map.of(
                "handle", "someone.else@okbank", "accountId", accountId, "creditCardId", cardId
        ), false).getStatusCode(), "exactly one source");

        // Another user can neither edit nor even see these.
        Map<String, Map<String, Object>> edits = new java.util.LinkedHashMap<>();
        edits.put("/api/accounts/" + accountId, Map.of("bankId", bank, "accountType", "SAVINGS", "currency", "INR"));
        edits.put("/api/credit-cards/" + cardId, Map.of("bankId", bank, "cardName", "Theirs", "currency", "INR"));
        edits.put("/api/upi-ids/" + upiId, Map.of("handle", "theirs@okbank", "accountId", accountId));
        edits.forEach((url, body) ->
                assertEquals(HttpStatus.NOT_FOUND, call(other, HttpMethod.PUT, url, body, false).getStatusCode(), url));
        assertTrue(list(json(call(token, HttpMethod.GET, "/api/accounts"))).stream().anyMatch(a -> a.get("id").asLong() == accountId));
    }

    @Test
    @DisplayName("deleting a card takes its statements, transactions and UPI IDs, and frees the bank side of its bill payment")
    void deletingACardTakesItsStatementsTransactionsAndUpiIdsAndFreesTheBankSideOfItsBillPayment() {
        String token = TestJwtConfiguration.token("kc-del-src", "delsrc@test.com", "Del");
        String other = TestJwtConfiguration.token("kc-del-src-2", "delsrc2@test.com", "Other");
        long bank = list(json(call(token, HttpMethod.GET, "/api/banks"))).stream()
                .filter(b -> b.get("kind").asText().equals("BANK")).findFirst().orElseThrow().get("id").asLong();
        long accountId = json(call(token, HttpMethod.POST, "/api/accounts", Map.of(
                "bankId", bank, "nickname", "Main", "accountType", "SAVINGS", "currency", "INR"
        ))).get("id").asLong();
        long cardId = json(call(token, HttpMethod.POST, "/api/credit-cards", Map.of(
                "bankId", bank, "cardName", "Old card", "currency", "INR"
        ))).get("id").asLong();
        call(token, HttpMethod.POST, "/api/upi-ids", Map.of("handle", "old@okcard", "creditCardId", cardId));
        upload(token, "creditCardId", cardId, "card.csv", """
                Date,Description,Amount
                03/03/2026,Example Books,1000.00
                20/03/2026,PAYMENT RECEIVED THANK YOU,-1000.00""");
        upload(token, "accountId", accountId, "bank.csv", """
                Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
                19/03/2026,CC PAYMENT EXAMPLE CARD,1000.00,,9000.00
                21/03/2026,UPI-CORNER SHOP-shop@okbank-1,80.00,,8920.00""");
        Supplier<JsonNode> billPaid = () -> txns(token).stream()
                .filter(t -> t.get("description").asText().startsWith("CC PAYMENT")).findFirst().orElseThrow();
        assertTrue(billPaid.get().get("transfer").asBoolean(), "paired with the card's payment");

        // Another user can't see or delete it.
        assertEquals(HttpStatus.NOT_FOUND, call(other, HttpMethod.GET, "/api/credit-cards/" + cardId + "/usage", null, false).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, call(other, HttpMethod.DELETE, "/api/credit-cards/" + cardId, null, false).getStatusCode());

        JsonNode usage = json(call(token, HttpMethod.GET, "/api/credit-cards/" + cardId + "/usage"));
        assertEquals(1, usage.get("statements").asInt());
        assertEquals(2, usage.get("transactions").asInt());
        assertEquals(1, usage.get("upiIds").asInt());

        assertEquals(HttpStatus.NO_CONTENT, call(token, HttpMethod.DELETE, "/api/credit-cards/" + cardId).getStatusCode());
        assertTrue(json(call(token, HttpMethod.GET, "/api/credit-cards")).isEmpty());
        assertTrue(json(call(token, HttpMethod.GET, "/api/upi-ids")).isEmpty());
        assertEquals(1, json(call(token, HttpMethod.GET, "/api/statements")).size(), "only the bank statement is left");
        assertEquals(2, txns(token).size(), "the card's two transactions are gone");
        // With the card gone, the bill payment is money that left the bank again.
        assertTrue(!billPaid.get().get("transfer").asBoolean());
        assertEquals(HttpStatus.NOT_FOUND, call(token, HttpMethod.DELETE, "/api/credit-cards/" + cardId, null, false).getStatusCode());

        // An account goes the same way.
        assertEquals(2, json(call(token, HttpMethod.GET, "/api/accounts/" + accountId + "/usage")).get("transactions").asInt());
        assertEquals(HttpStatus.NO_CONTENT, call(token, HttpMethod.DELETE, "/api/accounts/" + accountId).getStatusCode());
        assertTrue(json(call(token, HttpMethod.GET, "/api/accounts")).isEmpty());
        assertTrue(txns(token).isEmpty());
        assertTrue(json(call(token, HttpMethod.GET, "/api/statements")).isEmpty());
    }

    private List<JsonNode> txns(String token) {
        return list(json(call(token, HttpMethod.GET, "/api/transactions?size=200")).get("content"));
    }

    private void upload(String token, String field, long id, String name, String csv) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(csv.getBytes(StandardCharsets.UTF_8)) {
            @Override public String getFilename() { return name; }
        });
        body.add(field, String.valueOf(id));
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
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
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        if (body != null) headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> r = rest.exchange(url, method, new HttpEntity<>(body, headers), String.class);
        if (check) assertTrue(r.getStatusCode().is2xxSuccessful(), method + " " + url + " -> " + r.getStatusCode() + " " + r.getBody());
        return r;
    }

    private JsonNode json(ResponseEntity<String> response) {
        return json.readTree(response.getBody());
    }

    private static List<JsonNode> list(JsonNode node) {
        return IntStream.range(0, node.size()).mapToObj(node::get).toList();
    }
}
