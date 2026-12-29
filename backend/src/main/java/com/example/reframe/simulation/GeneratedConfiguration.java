package com.example.reframe.simulation;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// What the model must return. The same limits as CreateSimulationRequest, so a result can be created as is.
public record GeneratedConfiguration(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 2000) String description,
        @NotNull SimulationType type,
        @NotBlank @Size(max = 2000) String aiRole,
        @NotBlank @Size(max = 2000) String userRole,
        @NotBlank @Size(max = 2000) String objective,
        @NotNull Difficulty difficulty,
        @NotBlank @Size(max = 2000) String aiBehavior,
        @NotEmpty @Size(max = 10) List<@NotBlank @Size(max = 300) String> evaluationCriteria) {
}
