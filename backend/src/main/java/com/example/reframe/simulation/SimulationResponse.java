package com.example.reframe.simulation;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SimulationResponse(
        UUID id,
        String title,
        String description,
        SimulationType type,
        SimulationStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {

    public static SimulationResponse from(Simulation s) {
        return new SimulationResponse(s.getId(), s.getTitle(), s.getDescription(), s.getType(),
                s.getStatus(), s.getCreatedAt(), s.getUpdatedAt());
    }
}
