package com.recruitspeakers.app.api;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
public record CreatePerformanceRequest(
    @JsonProperty("full_name") String fullName,
    @JsonProperty("full_name_hint") String fullNameHint,
    String title,
    @JsonProperty("event_date") LocalDate eventDate,
    String city,
    @JsonProperty("venue_type") String venueType,
    @JsonProperty("source_url") String sourceUrl,
    @JsonProperty("reported_by_self") Boolean reportedBySelf,
    String source,
    @JsonProperty("speaker_id") @JsonAlias("speakerId") Long speakerId,
    @JsonProperty("conference_id") @JsonAlias("conferenceId") Long conferenceId
) {}
