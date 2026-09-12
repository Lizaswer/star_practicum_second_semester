package com.recruitspeakers.app.domain;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("performances")
public class Performance {
    @Id
    private Long id;
    private Long conferenceId;
    private Long speakerId;
    private String title;
    private String status;
    private String source;
    private String sourceUrl;
    private String fullName;
    private String fullNameHint;
    private java.time.LocalDate eventDate;
    private String city;
    private String venueType;
    private String qrToken;
    private java.time.LocalDateTime createdAt;
    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getConferenceId() { return conferenceId; }
    public void setConferenceId(Long value) { this.conferenceId = value; }
    public Long getSpeakerId() { return speakerId; }
    public void setSpeakerId(Long value) { this.speakerId = value; }
    public String getTitle() { return title; }
    public void setTitle(String value) { this.title = value; }
    public String getStatus() { return status; }
    public void setStatus(String value) { this.status = value; }
    public String getSource() { return source; }
    public void setSource(String value) { this.source = value; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String value) { this.sourceUrl = value; }
    public String getFullName() { return fullName; }
    public void setFullName(String value) { this.fullName = value; }
    public String getFullNameHint() { return fullNameHint; }
    public void setFullNameHint(String value) { this.fullNameHint = value; }
    public java.time.LocalDate getEventDate() { return eventDate; }
    public void setEventDate(java.time.LocalDate value) { this.eventDate = value; }
    public String getCity() { return city; }
    public void setCity(String value) { this.city = value; }
    public String getVenueType() { return venueType; }
    public void setVenueType(String value) { this.venueType = value; }
    public String getQrToken() { return qrToken; }
    public void setQrToken(String value) { this.qrToken = value; }
    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime value) { this.createdAt = value; }
}
