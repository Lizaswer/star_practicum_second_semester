package com.recruitspeakers.app.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("speaker_topics")
public class SpeakerTopic {

    @Id
    private Long id;

    private Long speakerId;

    private String topic;

    public SpeakerTopic() {
    }

    public SpeakerTopic(Long id, Long speakerId, String topic) {
        this.id = id;
        this.speakerId = speakerId;
        this.topic = topic;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSpeakerId() {
        return speakerId;
    }

    public void setSpeakerId(Long speakerId) {
        this.speakerId = speakerId;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }
}