package com.example.reframe.simulation;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.reframe.simulation.exceptions.SimulationNotEditableException;
import com.example.reframe.simulation.exceptions.SimulationNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SimulationService {

    private final SimulationRepository simulations;

    public Simulation createSimulation(CreateSimulationRequest request) {
        Simulation simulation = new Simulation();
        simulation.setTitle(request.title());
        simulation.setDescription(request.description());
        simulation.setType(request.type());
        simulation.setStatus(SimulationStatus.IN_PROGRESS);
        return simulations.save(simulation);
    }

    // Replaces title, description and type; the status is never changed here.
    @Transactional
    public Simulation updateSimulation(UUID id, CreateSimulationRequest request) {
        Simulation simulation = getSimulationById(id);
        if (simulation.getStatus() == SimulationStatus.COMPLETED) {
            throw new SimulationNotEditableException(id, simulation.getStatus());
        }
        simulation.setTitle(request.title());
        simulation.setDescription(request.description());
        simulation.setType(request.type());
        return simulation;
    }

    public List<Simulation> getSimulations() {
        return simulations.findAll(Sort.by(Sort.Direction.DESC, "updatedAt"));
    }

    public Simulation getSimulationById(UUID id) {
        return simulations.findById(id).orElseThrow(() -> new SimulationNotFoundException(id));
    }
}
