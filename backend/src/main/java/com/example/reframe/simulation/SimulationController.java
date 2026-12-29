package com.example.reframe.simulation;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/simulations")
@RequiredArgsConstructor
public class SimulationController {

    private final SimulationService simulationService;
    private final SimulationGenerator generator;

    @GetMapping
    public List<SimulationResponse> getSimulations() {
        return simulationService.getSimulations().stream().map(SimulationResponse::from).toList();
    }

    @PostMapping("/generate")
    public GeneratedConfiguration generate(@Valid @RequestBody GenerateRequest request, HttpServletRequest http) {
        String forwarded = http.getHeader("X-Forwarded-For");
        String client = forwarded == null || forwarded.isBlank() ? http.getRemoteAddr()
                : forwarded.split(",")[0].trim();
        return generator.generate(request.prompt().trim(), client);
    }

    @PostMapping
    public SimulationResponse createSimulation(@Valid @RequestBody CreateSimulationRequest request) {
        return SimulationResponse.from(simulationService.createSimulation(request));
    }

    @GetMapping("/{id}")
    public SimulationResponse getSimulationById(@PathVariable UUID id) {
        return SimulationResponse.from(simulationService.getSimulationById(id));
    }

    @PutMapping("/{id}")
    public SimulationResponse updateSimulation(@PathVariable UUID id,
            @Valid @RequestBody CreateSimulationRequest request) {
        return SimulationResponse.from(simulationService.updateSimulation(id, request));
    }

    @DeleteMapping("/{id}")
    public SimulationResponse deleteSimulation(@PathVariable UUID id) {
        return SimulationResponse.from(simulationService.deleteSimulation(id));
    }
}
