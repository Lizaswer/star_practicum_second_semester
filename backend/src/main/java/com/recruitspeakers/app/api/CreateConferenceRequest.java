package com.recruitspeakers.app.api;

public record CreateConferenceRequest(
        String title,
        String description,
        String startDate,   // ISO-формат: "2026-05-01"
        String endDate,
        String location,
        Long organizerId,
        String venueType
) {}