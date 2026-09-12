package com.recruitspeakers.app.api;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
public record VerifyPerformanceRequest(
    String action,
    @JsonProperty("match_candidate_id") @JsonAlias("matchCandidateId") Long matchCandidateId,
    @JsonProperty("speaker_id") @JsonAlias("speakerId") Long speakerId,
    String decision
) {
    public String resolvedAction() {
        String legacy = decision == null ? null : switch (decision) {
            case "confirmed" -> "confirm";
            case "rejected" -> "reject";
            default -> throw new IllegalArgumentException("Decision must be confirmed or rejected");
        };
        if (action != null && legacy != null && !action.equals(legacy))
            throw new IllegalArgumentException("Conflicting action and decision");
        String result = action == null ? legacy : action;
        if (!"confirm".equals(result) && !"reject".equals(result))
            throw new IllegalArgumentException("Action must be confirm or reject");
        return result;
    }
}
