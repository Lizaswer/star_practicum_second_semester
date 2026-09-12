package com.recruitspeakers.app.api;
import com.recruitspeakers.app.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Value;
import com.google.zxing.*;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import java.io.ByteArrayOutputStream;
@RestController
@RequestMapping("/api/performances")
public class PerformanceQrController {
    private final PerformanceService performances;
    @Value("${app.public-base-url:http://localhost:8080}") private String baseUrl;
    @Value("${app.telegram-bot-username:}") private String botUsername;
    public PerformanceQrController(PerformanceService performances) {this.performances=performances;}
    @GetMapping(value="/{id}/qr",produces=MediaType.IMAGE_PNG_VALUE)
    public byte[] qr(@PathVariable Long id) throws java.io.IOException,WriterException {
        var p=performances.getById(id);performances.byToken(p.getQrToken());
        String link=botUsername.isBlank()?baseUrl.replaceAll("/+$","")+"/nps.html?token="+p.getQrToken():"https://t.me/"+botUsername+"?start="+p.getQrToken();
        var matrix=new QRCodeWriter().encode(link,BarcodeFormat.QR_CODE,300,300);var out=new ByteArrayOutputStream();MatrixToImageWriter.writeToStream(matrix,"PNG",out);return out.toByteArray();
    }
}
