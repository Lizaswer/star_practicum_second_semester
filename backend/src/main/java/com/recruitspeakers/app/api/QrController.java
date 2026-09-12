package com.recruitspeakers.app.api;

import com.recruitspeakers.app.service.QrService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
public class QrController {

    private final QrService qrService;

    public QrController(
            QrService qrService
    ) {
        this.qrService = qrService;
    }

    /**
     * Получить QR-код конференции в PNG.
     *
     * GET /api/events/{id}/qr
     */
    @GetMapping(
            value = "/{id}/qr",
            produces = MediaType.IMAGE_PNG_VALUE
    )
    public ResponseEntity<byte[]> getQr(
            @PathVariable Long id
    ) {

        byte[] qr =
                qrService.generateConferenceQr(id);

        return ResponseEntity
                .ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"event-" + id + "-qr.png\""
                )
                .contentType(
                        MediaType.IMAGE_PNG
                )
                .contentLength(
                        qr.length
                )
                .body(qr);
    }
}