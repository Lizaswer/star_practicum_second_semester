package com.recruitspeakers.app.api;

public record CreateTalkRequest(
        String title,
        String abstractText,
        Long conferenceId,
        Long speakerId
) {}