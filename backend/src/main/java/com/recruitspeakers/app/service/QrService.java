package com.recruitspeakers.app.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.recruitspeakers.app.domain.Conference;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class QrService {

    private static final int QR_WIDTH = 300;
    private static final int QR_HEIGHT = 300;

    private final ConferenceService conferenceService;

    public QrService(
            ConferenceService conferenceService
    ) {
        this.conferenceService = conferenceService;
    }

    /**
     * Генерирует PNG QR-код для конференции.
     *
     * В QR помещается существующий qrToken конференции.
     */
    public byte[] generateConferenceQr(
            Long conferenceId
    ) {

        if (conferenceId == null) {
            throw new IllegalArgumentException(
                    "Conference ID is required"
            );
        }

        Conference conference =
                conferenceService.getById(
                        conferenceId
                );

        String qrToken =
                conference.getQrToken();

        if (qrToken == null ||
                qrToken.isBlank()) {

            throw new IllegalArgumentException(
                    "Conference QR token is missing"
            );
        }

        try {

            QRCodeWriter qrCodeWriter =
                    new QRCodeWriter();

            BitMatrix bitMatrix =
                    qrCodeWriter.encode(
                            qrToken,
                            BarcodeFormat.QR_CODE,
                            QR_WIDTH,
                            QR_HEIGHT
                    );

            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();

            MatrixToImageWriter.writeToStream(
                    bitMatrix,
                    "PNG",
                    outputStream
            );

            return outputStream.toByteArray();

        } catch (WriterException |
                 IOException ex) {

            throw new IllegalStateException(
                    "Failed to generate QR code",
                    ex
            );
        }
    }
}