package com.recruitspeakers.app.api;

import com.recruitspeakers.app.service.ExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final ExportService exportService;

    public ExportController(
            ExportService exportService
    ) {
        this.exportService = exportService;
    }

    /**
     * Экспорт списка спикеров в CSV.
     *
     * GET /api/export/speakers.csv
     */
    @GetMapping(
            value = "/speakers.csv",
            produces = "text/csv"
    )
    public ResponseEntity<byte[]> exportSpeakersCsv() {

        byte[] csv =
                exportService.exportSpeakersCsv();

        return ResponseEntity
                .ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"speakers.csv\""
                )
                .contentType(
                        new MediaType(
                                "text",
                                "csv"
                        )
                )
                .contentLength(
                        csv.length
                )
                .body(csv);
    }
}