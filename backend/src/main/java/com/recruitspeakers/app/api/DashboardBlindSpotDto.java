package com.recruitspeakers.app.api;

public record DashboardBlindSpotDto(
        String type,
        String value,
        Long performancesCount
) {
}