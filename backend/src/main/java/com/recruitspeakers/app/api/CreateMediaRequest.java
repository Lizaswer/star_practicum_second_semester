package com.recruitspeakers.app.api;

public record CreateMediaRequest(
        Long performanceId,
        String mediaType,
        String url,
        String title
) {
}