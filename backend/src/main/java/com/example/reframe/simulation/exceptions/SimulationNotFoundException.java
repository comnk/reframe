package com.example.reframe.simulation.exceptions;

import java.util.UUID;

public class SimulationNotFoundException extends RuntimeException {

    public SimulationNotFoundException(UUID id) {
        super("Simulation not found: " + id);
    }
}
