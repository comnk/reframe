package com.example.reframe.simulation.exceptions;

import java.util.UUID;

import com.example.reframe.simulation.SimulationStatus;

public class SimulationNotEditableException extends RuntimeException {

    public SimulationNotEditableException(UUID id, SimulationStatus status) {
        super("Simulation " + id + " is " + status + " and can no longer be edited.");
    }
}
