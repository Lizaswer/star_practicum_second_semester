package com.recruitspeakers.app.api;
import com.recruitspeakers.app.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.*;
@RestController
@RequestMapping("/api")
public class VerificationController {
    private final VerificationService verification;
    private final PerformanceService performances;
    public VerificationController(VerificationService verification,PerformanceService performances) {this.verification=verification;this.performances=performances;}
    @GetMapping("/verification-queue") public List<Map<String,Object>> queue() {return verification.getVerificationQueue();}
    @PatchMapping("/performances/{id}/verify") public Map<String,Object> verify(@PathVariable Long id,@RequestBody VerifyPerformanceRequest r,@AuthenticationPrincipal Jwt jwt) {
        return performances.dto(verification.verify(id,r,Long.valueOf(jwt.getSubject())));
    }
}
