package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.audit.Audited;
import com.miser.moneyTracker.metrics.MiserMetrics;
import com.miser.moneyTracker.model.StoredStatementFile;
import com.miser.moneyTracker.repository.UserDataRepository;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.DataExportService;
import com.miser.moneyTracker.storage.StatementStorage;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataExportServiceImpl implements DataExportService {

    private static final Pattern UUID_PREFIX =
            Pattern.compile("^[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}-");

    private final UserDataRepository userDataRepository;
    private final StatementStorage storage;
    private final CurrentUserService currentUser;
    private final ObjectMapper json;
    private final MiserMetrics metrics;

    // I/O errors propagate unchanged (not wrapped).
    @Audited("user.export")
    @SneakyThrows
    @Transactional(readOnly = true)
    @Override
    public byte[] export(boolean includeFiles) {
        long userId = currentUser.getCurrentUserId();
        Map<String, List<Map<String, Object>>> sections = new LinkedHashMap<>();
        sections.put("profile.json", userDataRepository.findProfile(userId));
        sections.put("accounts.json", userDataRepository.findAccounts(userId));
        sections.put("credit_cards.json", userDataRepository.findCreditCards(userId));
        sections.put("statements.json", userDataRepository.findStatements(userId));
        sections.put("budgets.json", userDataRepository.findBudgets(userId));
        sections.put("goals.json", userDataRepository.findGoals(userId));
        sections.put("goal_contributions.json", userDataRepository.findGoalContributions(userId));
        sections.put("payee_rules.json", userDataRepository.findPayeeRules(userId));
        sections.put("upi_ids.json", userDataRepository.findUpiIds(userId));
        sections.put("health_labels.json", userDataRepository.findHealthLabels(userId));
        sections.put("suggestion_feedback.json", userDataRepository.findSuggestionFeedback(userId));
        List<Map<String, Object>> transactions = userDataRepository.findTransactions(userId);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            entry(zip, "README.txt", readme().getBytes(StandardCharsets.UTF_8));
            for (Map.Entry<String, List<Map<String, Object>>> section : sections.entrySet()) {
                entry(zip, section.getKey(), json.writerWithDefaultPrettyPrinter().writeValueAsBytes(section.getValue()));
            }
            entry(zip, "transactions.json", json.writerWithDefaultPrettyPrinter().writeValueAsBytes(transactions));
            entry(zip, "transactions.csv", csv(transactions));
            if (includeFiles) {
                for (StoredStatementFile file : userDataRepository.findStatementFiles(userId)) {
                    byte[] bytes;
                    try {
                        bytes = storage.load(file.storageKey());
                    } catch (Exception e) { // includes a missing local file (IOException)
                        log.warn("Export: statement file {} unavailable ({})", file.statementId(), e.getClass().getSimpleName());
                        continue;
                    }
                    entry(zip, "statement-files/" + file.statementId() + "-" + originalName(file.storageKey()), bytes);
                }
            }
        }
        metrics.dataExported(includeFiles);
        return out.toByteArray();
    }

    private static void entry(ZipOutputStream zip, String name, byte[] bytes) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(bytes);
        zip.closeEntry();
    }

    /** Storage keys look like "&lt;userId&gt;/&lt;uuid&gt;-&lt;original name&gt;". */
    private static String originalName(String key) {
        return UUID_PREFIX.matcher(key.substring(key.lastIndexOf('/') + 1)).replaceFirst("");
    }

    private static byte[] csv(List<Map<String, Object>> rows) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        String[] headers = rows.isEmpty() ? new String[] {"id"} : rows.get(0).keySet().toArray(String[]::new);
        try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.builder().setHeader(headers).build())) {
            for (Map<String, Object> row : rows) printer.printRecord(row.values());
        }
        return out.toByteArray();
    }

    private static String readme() {
        return "Miser data export (" + LocalDate.now() + ")\n" + """

                profile.json             your account
                accounts.json            bank accounts
                credit_cards.json        credit cards
                statements.json          uploaded statements (metadata)
                transactions.json/.csv   all transactions; is_transfer = moved between your own accounts
                budgets.json             monthly category budgets
                goals.json               savings goals
                goal_contributions.json  money added to / withdrawn from goals
                upi_ids.json             your UPI IDs and what each pays from
                payee_rules.json         your "this payee is always this category" rules
                health_labels.json       sub-categories you marked healthy, unhealthy or neutral
                suggestion_feedback.json savings suggestions you accepted, dismissed or marked done
                statement-files/         original uploaded files (only if requested)
                """;
    }
}
