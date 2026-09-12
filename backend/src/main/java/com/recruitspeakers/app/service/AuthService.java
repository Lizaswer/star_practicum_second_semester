package com.recruitspeakers.app.service;

import com.recruitspeakers.app.domain.User;
import com.recruitspeakers.app.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.NoSuchElementException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    @org.springframework.beans.factory.annotation.Value("${app.jwt.expiration-minutes:60}") private long expirationMinutes;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public String login(String email, String password) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        User user = userRepository
                .findByEmailIgnoreCase(email.trim())
                .orElseThrow(() ->
                        new org.springframework.security.authentication.BadCredentialsException(
                                "Invalid email or password"
                        )
                );

        if (user.getPasswordHash() == null ||
                !passwordEncoder.matches(
                        password,
                        user.getPasswordHash()
                )) {

            throw new org.springframework.security.authentication.BadCredentialsException(
                    "Invalid email or password"
            );
        }

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("recruit-speakers")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expirationMinutes * 60))
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("role", user.getRole())
                .build();

        return jwtEncoder
                .encode(
                        JwtEncoderParameters.from(org.springframework.security.oauth2.jwt.JwsHeader.with(org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS256).build(), claims)
                )
                .getTokenValue();
    }

    /**
     * ВРЕМЕННО.
     * Используется только для генерации BCrypt-хеша
     * тестового пароля.
     */
    public String generatePasswordHash(String password) {
        return passwordEncoder.encode(password);
    }
}