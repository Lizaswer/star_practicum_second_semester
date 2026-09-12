package com.recruitspeakers.app.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("talks")
public class Talk {

    @Id
    private Long id;

    private String title;
    private String abstractText;
    private String status;        // PROPOSED / ACCEPTED / REJECTED / DONE
    private Long conferenceId;    // conferences.id
    private Long speakerId;       // users.id

    public Talk() {
    }

    public Talk(Long id, String title, String abstractText,
                String status, Long conferenceId, Long speakerId) {
        this.id = id;
        this.title = title;
        this.abstractText = abstractText;
        this.status = status;
        this.conferenceId = conferenceId;
        this.speakerId = speakerId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAbstractText() { return abstractText; }
    public void setAbstractText(String abstractText) { this.abstractText = abstractText; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getConferenceId() { return conferenceId; }
    public void setConferenceId(Long conferenceId) { this.conferenceId = conferenceId; }

    public Long getSpeakerId() { return speakerId; }
    public void setSpeakerId(Long speakerId) { this.speakerId = speakerId; }
}