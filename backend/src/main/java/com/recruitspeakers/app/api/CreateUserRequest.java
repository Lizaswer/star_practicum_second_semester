package com.recruitspeakers.app.api;

public record CreateUserRequest(
        String name,
        String email,
        String password,
        String role,
        String bio,
        String city,
        String position,
        Integer externalTalksCount,
        Double nps,
        String potential,
        Boolean promotionCandidate
) {
}