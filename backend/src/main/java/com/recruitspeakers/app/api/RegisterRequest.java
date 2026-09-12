package com.recruitspeakers.app.api;

public record RegisterRequest(
        String name,
        String email,
        String role,
        String bio,
        String city,
        String position,
        Integer externalTalksCount,
        Double nps,
        String potential,
        Boolean promotionCandidate,
        String password
) {}