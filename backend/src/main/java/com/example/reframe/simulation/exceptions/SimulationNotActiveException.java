package com.example.reframe.simulation.exceptions;

import java.util.UUID;

import com.example.reframe.simulation.SimulationStatus;

public class SimulationNotActiveException extends RuntimeException {

    public SimulationNotActiveException(UUID id, SimulationStatus status) {
        super("Simulation " + id + " is " + status + " and is not accepting turns.");
    }
}
