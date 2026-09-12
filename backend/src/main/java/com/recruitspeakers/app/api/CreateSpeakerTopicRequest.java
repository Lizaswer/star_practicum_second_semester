package com.recruitspeakers.app.api;

public record CreateSpeakerTopicRequest(
        Long speakerId,
        String topic
) {}