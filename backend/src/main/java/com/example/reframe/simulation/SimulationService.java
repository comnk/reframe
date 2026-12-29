package com.example.reframe.simulation;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.reframe.simulation.exceptions.SimulationNotActiveException;
import com.example.reframe.simulation.exceptions.SimulationNotEditableException;
import com.example.reframe.simulation.exceptions.SimulationNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SimulationService {

    private final SimulationRepository simulations;

    public Simulation createSimulation(CreateSimulationRequest request) {
        Simulation simulation = new Simulation();
        apply(simulation, request);
        simulation.setStatus(SimulationStatus.IN_PROGRESS);
        return simulations.save(simulation);
    }

    @Transactional
    public Simulation updateSimulation(UUID id, CreateSimulationRequest request) {
        Simulation simulation = getSimulationById(id);
        if (simulation.getStatus() == SimulationStatus.COMPLETED) {
            throw new SimulationNotEditableException(id, simulation.getStatus());
        }
        apply(simulation, request);
        return simulation;
    }

    private void apply(Simulation simulation, CreateSimulationRequest request) {
        simulation.setTitle(request.title());
        simulation.setDescription(request.description());
        simulation.setType(request.type());
        simulation.setAiRole(request.aiRole());
        simulation.setUserRole(request.userRole());
        simulation.setObjective(request.objective());
        simulation.setDifficulty(request.difficulty());
        simulation.setAiBehavior(request.aiBehavior());
        simulation.setEvaluationCriteria(
                request.evaluationCriteria() == null ? new ArrayList<>() : new ArrayList<>(request.evaluationCriteria()));
    }

    @Transactional
    public Simulation recordTurn(UUID id) {
        Simulation simulation = getSimulationById(id);
        if (simulation.getStatus() != SimulationStatus.IN_PROGRESS) {
            throw new SimulationNotActiveException(id, simulation.getStatus());
        }
        simulation.setTurnCount(simulation.getTurnCount() + 1);
        if (simulation.getTurnCount() >= simulation.getMaxTurns()) {
            simulation.setStatus(SimulationStatus.COMPLETED);
        }
        return simulation;
    }

    public Simulation deleteSimulation(UUID id) {
        Simulation simulation = getSimulationById(id);
        simulations.delete(simulation);
        return simulation;
    }

    public List<Simulation> getSimulations() {
        return simulations.findAll(Sort.by(Sort.Direction.DESC, "updatedAt"));
    }

    public Simulation getSimulationById(UUID id) {
        return simulations.findById(id).orElseThrow(() -> new SimulationNotFoundException(id));
    }
}
