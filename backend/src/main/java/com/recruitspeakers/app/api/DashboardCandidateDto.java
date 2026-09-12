package com.recruitspeakers.app.api;
public record DashboardCandidateDto(Long speakerId,String speakerName,String city,String position,Boolean potential,
    Boolean promotionCandidate,Long performancesCount,Double averageEvaluationScore,Double averageNpsScore,Double overallRating) {}
