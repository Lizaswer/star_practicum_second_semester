package com.recruitspeakers.app.api;

public record DashboardRatingDto(
        Long speakerId,
        String speakerName,
        Long performancesCount,
        Double averageEvaluationScore,
        Double averageNpsScore,
        Double overallRating
) {
}