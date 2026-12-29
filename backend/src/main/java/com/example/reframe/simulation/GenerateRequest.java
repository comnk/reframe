package com.example.reframe.simulation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenerateRequest(@NotBlank @Size(max = 2000) String prompt) {
}
