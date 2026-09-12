package com.recruitspeakers.app.api;

import com.recruitspeakers.app.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @RequestBody LoginRequest request
    ) {

        String token = authService.login(
                request.email(),
                request.password()
        );

        return ResponseEntity.ok(
                Map.of("token", token)
        );
    }

    @GetMapping("/me")
    public Map<String,Object> me(@org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {
        return Map.of("userId",Long.valueOf(jwt.getSubject()),"email",jwt.getClaimAsString("email"),"role",jwt.getClaimAsString("role"));
    }
}
