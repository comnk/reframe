package com.example.reframe.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.example.reframe.simulation.exceptions.SimulationNotActiveException;
import com.example.reframe.simulation.exceptions.SimulationNotEditableException;
import com.example.reframe.simulation.exceptions.SimulationNotFoundException;

class SimulationServiceTest {

    private final SimulationRepository repository = mock(SimulationRepository.class);
    private final SimulationService service = new SimulationService(repository);
    private final CreateSimulationRequest request = new CreateSimulationRequest("New title", "New text",
            SimulationType.DEBATE, "Skeptic", "Engineer", "Defend the plan", Difficulty.HARD, "Pushes back",
            List.of("Clear answers"));

    private Simulation stored(UUID id, SimulationStatus status) {
        Simulation s = new Simulation();
        s.setId(id);
        s.setTitle("Old title");
        s.setType(SimulationType.INTERVIEW);
        s.setStatus(status);
        when(repository.findById(id)).thenReturn(Optional.of(s));
        return s;
    }

    @Test
    void updateReplacesTheEditableFieldsAndKeepsTheStatus() {
        UUID id = UUID.randomUUID();
        stored(id, SimulationStatus.PAUSED);

        Simulation updated = service.updateSimulation(id, request);

        assertEquals("New title", updated.getTitle());
        assertEquals("New text", updated.getDescription());
        assertEquals(SimulationType.DEBATE, updated.getType());
        assertEquals("Skeptic", updated.getAiRole());
        assertEquals(Difficulty.HARD, updated.getDifficulty());
        assertEquals(List.of("Clear answers"), updated.getEvaluationCriteria());
        assertEquals(SimulationStatus.PAUSED, updated.getStatus());
    }

    @Test
    void aCompletedSimulationCannotBeUpdated() {
        UUID id = UUID.randomUUID();
        Simulation s = stored(id, SimulationStatus.COMPLETED);

        assertThrows(SimulationNotEditableException.class, () -> service.updateSimulation(id, request));
        assertEquals("Old title", s.getTitle());
    }

    @Test
    void aMissingSimulationCannotBeUpdated() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(SimulationNotFoundException.class, () -> service.updateSimulation(id, request));
    }

    @Test
    void deleteRemovesTheSimulationAndReturnsIt() {
        UUID id = UUID.randomUUID();
        Simulation s = stored(id, SimulationStatus.IN_PROGRESS);

        assertEquals(s, service.deleteSimulation(id));
        verify(repository).delete(s);
    }

    @Test
    void aMissingSimulationCannotBeDeleted() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(SimulationNotFoundException.class, () -> service.deleteSimulation(id));
        verify(repository, never()).delete(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void aTurnIsCountedAndTheSimulationStaysOpen() {
        UUID id = UUID.randomUUID();
        Simulation s = stored(id, SimulationStatus.IN_PROGRESS);
        s.setMaxTurns(3);

        service.recordTurn(id);

        assertEquals(1, s.getTurnCount());
        assertEquals(SimulationStatus.IN_PROGRESS, s.getStatus());
    }

    @Test
    void theLastTurnCompletesTheSimulation() {
        UUID id = UUID.randomUUID();
        Simulation s = stored(id, SimulationStatus.IN_PROGRESS);
        s.setMaxTurns(2);

        service.recordTurn(id);
        service.recordTurn(id);

        assertEquals(2, s.getTurnCount());
        assertEquals(SimulationStatus.COMPLETED, s.getStatus());
    }

    @Test
    void aCompletedSimulationTakesNoMoreTurns() {
        UUID id = UUID.randomUUID();
        Simulation s = stored(id, SimulationStatus.COMPLETED);

        assertThrows(SimulationNotActiveException.class, () -> service.recordTurn(id));
        assertEquals(0, s.getTurnCount());
    }

    @Test
    void aPausedSimulationTakesNoTurns() {
        UUID id = UUID.randomUUID();
        Simulation s = stored(id, SimulationStatus.PAUSED);

        assertThrows(SimulationNotActiveException.class, () -> service.recordTurn(id));
        assertEquals(0, s.getTurnCount());
        assertEquals(SimulationStatus.PAUSED, s.getStatus());
    }

    @Test
    void aTurnOnAMissingSimulationIsNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(SimulationNotFoundException.class, () -> service.recordTurn(id));
    }
}
