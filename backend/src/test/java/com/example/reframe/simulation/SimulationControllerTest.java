package com.example.reframe.simulation;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.reframe.ApiExceptionHandler;
import com.example.reframe.simulation.exceptions.GenerationException;
import com.example.reframe.simulation.exceptions.SimulationNotEditableException;
import com.example.reframe.simulation.exceptions.SimulationNotFoundException;

// Standalone MockMvc: no Spring context and no database.
class SimulationControllerTest {

        private final SimulationService service = mock(SimulationService.class);
        private final SimulationGenerator generator = mock(SimulationGenerator.class);
        private final MockMvc mvc = MockMvcBuilders
                        .standaloneSetup(new SimulationController(service, generator))
                        .setControllerAdvice(new ApiExceptionHandler())
                        .build();

        private org.springframework.test.web.servlet.ResultActions send(String json) throws Exception {
                return mvc.perform(post("/api/simulations").contentType(MediaType.APPLICATION_JSON).content(json));
        }

        @Test
        void validRequestReturnsExactlyTheThirteenResponseFields() throws Exception {
                Simulation saved = new Simulation();
                saved.setId(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"));
                saved.setTitle("System Design Interview");
                saved.setDescription("Practice defending a distributed system architecture.");
                saved.setType(SimulationType.INTERVIEW);
                saved.setStatus(SimulationStatus.IN_PROGRESS);
                saved.setCreatedAt(OffsetDateTime.parse("2026-12-27T10:00:00Z"));
                saved.setUpdatedAt(OffsetDateTime.parse("2026-12-27T10:00:00Z"));
                when(service.createSimulation(any())).thenReturn(saved);

                send("""
                                {"title": "System Design Interview",
                                 "description": "Practice defending a distributed system architecture.",
                                 "type": "INTERVIEW"}""")
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(13))
                                .andExpect(jsonPath("$.id").value("550e8400-e29b-41d4-a716-446655440000"))
                                .andExpect(jsonPath("$.title").value("System Design Interview"))
                                .andExpect(jsonPath("$.description")
                                                .value("Practice defending a distributed system architecture."))
                                .andExpect(jsonPath("$.type").value("INTERVIEW"))
                                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                                .andExpect(jsonPath("$.createdAt").value("2026-12-27T10:00:00Z"))
                                .andExpect(jsonPath("$.updatedAt").value("2026-12-27T10:00:00Z"));
        }

        private Simulation simulation(UUID id) {
                Simulation s = new Simulation();
                s.setId(id);
                s.setTitle("System Design Interview");
                s.setType(SimulationType.INTERVIEW);
                s.setStatus(SimulationStatus.IN_PROGRESS);
                s.setCreatedAt(OffsetDateTime.parse("2026-12-27T10:00:00Z"));
                s.setUpdatedAt(OffsetDateTime.parse("2026-12-27T10:00:00Z"));
                return s;
        }

        @Test
        void aMalformedIdIs400InTheErrorShape() throws Exception {
                mvc.perform(get("/api/simulations/abc"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.errors.id").value("must be a valid UUID"));
        }

        @Test
        void getByIdReturnsTheSimulation() throws Exception {
                UUID id = UUID.randomUUID();
                when(service.getSimulationById(id)).thenReturn(simulation(id));

                mvc.perform(get("/api/simulations/" + id))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(id.toString()))
                                .andExpect(jsonPath("$.length()").value(13));
        }

        @Test
        void getByIdOfAMissingSimulationIs404() throws Exception {
                UUID id = UUID.randomUUID();
                when(service.getSimulationById(id)).thenThrow(new SimulationNotFoundException(id));

                mvc.perform(get("/api/simulations/" + id))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.errors.id").value("Simulation not found: " + id));
        }

        @Test
        void getAllReturnsEverySimulation() throws Exception {
                when(service.getSimulations())
                                .thenReturn(List.of(simulation(UUID.randomUUID()), simulation(UUID.randomUUID())));

                mvc.perform(get("/api/simulations"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(2));
        }

        private org.springframework.test.web.servlet.ResultActions update(UUID id, String json) throws Exception {
                return mvc.perform(put("/api/simulations/" + id).contentType(MediaType.APPLICATION_JSON).content(json));
        }

        @Test
        void updateReturnsTheUpdatedSimulation() throws Exception {
                UUID id = UUID.randomUUID();
                when(service.updateSimulation(org.mockito.ArgumentMatchers.eq(id), any())).thenReturn(simulation(id));

                update(id, "{\"title\": \"System Design Interview\", \"type\": \"INTERVIEW\"}")
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(id.toString()))
                                .andExpect(jsonPath("$.length()").value(13));
        }

        @Test
        void updateOfAMissingSimulationIs404() throws Exception {
                UUID id = UUID.randomUUID();
                when(service.updateSimulation(org.mockito.ArgumentMatchers.eq(id), any()))
                                .thenThrow(new SimulationNotFoundException(id));

                update(id, "{\"title\": \"t\", \"type\": \"DEBATE\"}")
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.errors.id").exists());
        }

        @Test
        void updateOfACompletedSimulationIs409() throws Exception {
                UUID id = UUID.randomUUID();
                when(service.updateSimulation(org.mockito.ArgumentMatchers.eq(id), any()))
                                .thenThrow(new SimulationNotEditableException(id, SimulationStatus.COMPLETED));

                update(id, "{\"title\": \"t\", \"type\": \"DEBATE\"}")
                                .andExpect(status().isConflict())
                                .andExpect(jsonPath("$.errors.status").exists());
        }

        @Test
        void updateWithAnInvalidBodyIs400() throws Exception {
                update(UUID.randomUUID(), "{\"title\": \"\"}")
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.errors.title").exists())
                                .andExpect(jsonPath("$.errors.type").exists());
        }

        @Test
        void missingOrBlankTitleIsRejected() throws Exception {
                send("{\"description\": \"d\", \"type\": \"DEBATE\"}")
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.errors.title").exists());
                send("{\"title\": \"   \", \"type\": \"DEBATE\"}")
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.errors.title").exists());
        }

        @Test
        void titleOverTheColumnLengthIsRejected() throws Exception {
                send("{\"title\": \"" + "x".repeat(256) + "\", \"type\": \"DEBATE\"}")
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.errors.title").exists());
        }

        @Test
        void missingTypeIsRejected() throws Exception {
                send("{\"title\": \"t\"}")
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.errors.type").exists());
        }

        @Test
        void unknownTypeAndMalformedJsonAreRejected() throws Exception {
                send("{\"title\": \"t\", \"type\": \"FOO\"}")
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.errors.body").exists());
                send("not json")
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.errors.body").exists());
        }

        @Test
        void deleteReturnsTheDeletedSimulation() throws Exception {
                UUID id = UUID.randomUUID();
                when(service.deleteSimulation(id)).thenReturn(simulation(id));

                mvc.perform(delete("/api/simulations/" + id))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(id.toString()))
                                .andExpect(jsonPath("$.length()").value(13));
        }

        @Test
        void deleteOfAMissingSimulationIs404() throws Exception {
                UUID id = UUID.randomUUID();
                when(service.deleteSimulation(id)).thenThrow(new SimulationNotFoundException(id));

                mvc.perform(delete("/api/simulations/" + id))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.errors.id").exists());
        }

        private org.springframework.test.web.servlet.ResultActions generate(String json) throws Exception {
                return mvc.perform(post("/api/simulations/generate").contentType(MediaType.APPLICATION_JSON)
                                .header("X-Forwarded-For", "203.0.113.7, 10.0.0.1").content(json));
        }

        @Test
        void generateReturnsTheConfigurationAndUsesTheForwardedClient() throws Exception {
                when(generator.generate("Defend a decision", "203.0.113.7")).thenReturn(new GeneratedConfiguration(
                                "Defend a decision", "A scenario.", SimulationType.INTERVIEW, "Skeptic", "Candidate",
                                "Defend it", Difficulty.HARD, "Pushes back", List.of("Clear reasoning")));

                generate("{\"prompt\": \"  Defend a decision  \"}")
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.title").value("Defend a decision"))
                                .andExpect(jsonPath("$.type").value("INTERVIEW"))
                                .andExpect(jsonPath("$.difficulty").value("HARD"))
                                .andExpect(jsonPath("$.evaluationCriteria[0]").value("Clear reasoning"));
        }

        @Test
        void aBlankOrMissingPromptIs400() throws Exception {
                generate("{\"prompt\": \"   \"}").andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.errors.prompt").exists());
                generate("{}").andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.prompt").exists());
        }

        @Test
        void aPromptOver2000CharactersIs400() throws Exception {
                generate("{\"prompt\": \"" + "a".repeat(2001) + "\"}").andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.errors.prompt").exists());
        }

        @Test
        void aModelFailureIs502() throws Exception {
                when(generator.generate(any(), any())).thenThrow(new GenerationException(
                                org.springframework.http.HttpStatus.BAD_GATEWAY, "could not generate", null));

                generate("{\"prompt\": \"x\"}").andExpect(status().isBadGateway())
                                .andExpect(jsonPath("$.errors.generate").value("could not generate"));
        }

        @Test
        void aRateLimitIs429WithRetryAfter() throws Exception {
                when(generator.generate(any(), any())).thenThrow(new GenerationException(
                                org.springframework.http.HttpStatus.TOO_MANY_REQUESTS, "slow down", 42L));

                generate("{\"prompt\": \"x\"}").andExpect(status().isTooManyRequests())
                                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                                                .string("Retry-After", "42"))
                                .andExpect(jsonPath("$.errors.generate").value("slow down"));
        }
}
