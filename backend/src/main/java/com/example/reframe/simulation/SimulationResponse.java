package com.example.reframe.simulation;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record SimulationResponse(
        UUID id,
        String title,
        String description,
        SimulationType type,
        SimulationStatus status,
        String aiRole,
        String userRole,
        String objective,
        Difficulty difficulty,
        String aiBehavior,
        List<String> evaluationCriteria,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {

    public static SimulationResponse from(Simulation s) {
        return new SimulationResponse(s.getId(), s.getTitle(), s.getDescription(), s.getType(), s.getStatus(),
                s.getAiRole(), s.getUserRole(), s.getObjective(), s.getDifficulty(), s.getAiBehavior(),
                s.getEvaluationCriteria(), s.getCreatedAt(), s.getUpdatedAt());
    }
}
