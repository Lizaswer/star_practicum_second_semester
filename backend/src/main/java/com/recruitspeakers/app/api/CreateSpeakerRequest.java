package com.recruitspeakers.app.api;

public record CreateSpeakerRequest(
        Long userId,
        String city,
        String position,
        Integer externalTalksCount,
        Double nps,
        String potential,
        Boolean promotionCandidate
) {
}