package com.recruitspeakers.app.api;

public record LoginRequest(
        String email,
        String password
) {
}