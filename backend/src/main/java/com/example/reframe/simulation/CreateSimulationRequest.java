package com.example.reframe.simulation;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Only title and type are required; the rest of the configuration is optional.
public record CreateSimulationRequest(
        @NotBlank @Size(max = 255) String title,
        @Size(max = 2000) String description,
        @NotNull SimulationType type,
        @Size(max = 2000) String aiRole,
        @Size(max = 2000) String userRole,
        @Size(max = 2000) String objective,
        Difficulty difficulty,
        @Size(max = 2000) String aiBehavior,
        @Size(max = 10) List<@NotBlank @Size(max = 300) String> evaluationCriteria) {
}
