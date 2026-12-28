package com.example.reframe.simulation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/simulations")
public class SimulationController {
    @GetMapping
    public Simulation getSimulation() {
        // Implement logic to retrieve the simulation status
        return new Simulation();
    }

    @PostMapping
    public Simulation createSimulation() {
        // Implement logic to create a new simulation
        return new Simulation();
    }

    @GetMapping("/types")
    public SimulationType[] getSimulationTypes() {
        return SimulationType.values();
    }

    @GetMapping("/{id}")
    public Simulation getSimulationById(@PathVariable String id) {
        // Implement logic to retrieve a simulation by its ID
        return new Simulation();
    }
}
