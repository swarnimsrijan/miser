package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.response.StatementResponse;
import com.miser.moneyTracker.service.StatementService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/statements")
@RequiredArgsConstructor
public class StatementController {

    private final StatementService statementService;

    /** Schema-only description of the multipart form (documents the real contract in OpenAPI). */
    @io.swagger.v3.oas.annotations.media.Schema(name = "StatementUploadForm", requiredProperties = {"file"})
    record UploadForm(
            @io.swagger.v3.oas.annotations.media.Schema(type = "string", format = "binary") String file,
            Long accountId,
            Long creditCardId,
            @io.swagger.v3.oas.annotations.media.Schema(description = "Password of an encrypted PDF/XLSX. Form field only, never in the URL.")
            String password) {}

    @Operation(operationId = "upload")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @io.swagger.v3.oas.annotations.media.Content(
            mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = UploadForm.class)))
    @ResponseStatus(HttpStatus.CREATED)
    /**
     * Multipart upload. {@code password} (for encrypted PDF/XLSX statements) must
     * be sent as a multipart form field: query strings end up in access logs,
     * so a password in the URL is rejected.
     */
    public StatementResponse upload(@Parameter(hidden = true) @RequestParam("file") MultipartFile file,
                                    @Parameter(hidden = true) @RequestParam(required = false) Long accountId,
                                    @Parameter(hidden = true) @RequestParam(required = false) Long creditCardId,
                                    @Parameter(hidden = true) @RequestParam(required = false) String password,
                                    HttpServletRequest request) {
        String query = request.getQueryString();
        if (query != null && query.matches("(?i)(^|.*&)password=.*")) {
            throw new IllegalArgumentException(
                    "Send the statement password as a form field, not in the URL");
        }
        return statementService.upload(file, accountId, creditCardId, password);
    }

    @Operation(operationId = "getAll_2")
    @GetMapping
    public List<StatementResponse> getAll() {
        return statementService.getAllForCurrentUser();
    }

    @Operation(operationId = "delete_2")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        statementService.delete(id);
    }
}
