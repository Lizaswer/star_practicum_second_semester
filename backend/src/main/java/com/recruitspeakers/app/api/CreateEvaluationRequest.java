package com.recruitspeakers.app.api;

public record CreateEvaluationRequest(
        Long performanceId,
        Integer scoreStructure,
        Integer scoreExpertise,
        Integer scoreDelivery,
        Integer scoreAudience,
        Integer scoreMaterials,
        Boolean recommend,
        String comment
) {
}