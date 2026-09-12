package com.recruitspeakers.app.api;

public record MatchRequest(
        Long performanceId,
        String speakerName
) {
}