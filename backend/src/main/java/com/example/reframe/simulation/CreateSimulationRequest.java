package com.example.reframe.simulation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateSimulationRequest(
        @NotBlank @Size(max = 255) String title,
        String description,
        @NotNull SimulationType type) {
}
