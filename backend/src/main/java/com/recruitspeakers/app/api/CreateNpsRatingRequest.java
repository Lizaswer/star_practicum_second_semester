package com.recruitspeakers.app.api;

public record CreateNpsRatingRequest(
        @com.fasterxml.jackson.annotation.JsonProperty("performance_id") @com.fasterxml.jackson.annotation.JsonAlias("performanceId") Long performanceId,
        Integer score,
        String comment
) {
}