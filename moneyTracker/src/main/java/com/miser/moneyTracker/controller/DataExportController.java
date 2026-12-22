package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.service.DataExportService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/me/export")
@RequiredArgsConstructor
public class DataExportController {

    private final DataExportService export;

    /** Download all your data as a ZIP. {@code includeFiles=true} adds the original statement files. */
    @Operation(operationId = "download")
    @GetMapping(produces = "application/zip")
    @ApiResponse(responseCode = "200", description = "ZIP archive",
            content = @Content(mediaType = "application/zip", schema = @Schema(type = "string", format = "binary")))
    public ResponseEntity<byte[]> download(@RequestParam(defaultValue = "false") boolean includeFiles) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/zip"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("miser-export-" + LocalDate.now() + ".zip").build().toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(export.export(includeFiles));
    }
}
