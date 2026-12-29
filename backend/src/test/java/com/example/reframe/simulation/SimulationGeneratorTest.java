package com.example.reframe.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;

import com.example.reframe.simulation.exceptions.GenerationException;

import jakarta.validation.Validation;

class SimulationGeneratorTest {

    private final ChatClient chat = mock(ChatClient.class, RETURNS_DEEP_STUBS);
    private final GenerationLimiter limiter = new GenerationLimiter(1000, 1000, 1000);

    private SimulationGenerator generator(int maxConcurrent, Duration slotWait, Duration timeout) {
        return new SimulationGenerator(chat, Validation.buildDefaultValidatorFactory().getValidator(), limiter,
                maxConcurrent, slotWait, timeout);
    }

    private SimulationGenerator generator() {
        return generator(3, Duration.ofMillis(50), Duration.ofSeconds(5));
    }

    private static GeneratedConfiguration config(String title) {
        return new GeneratedConfiguration(title, "A scenario.", SimulationType.INTERVIEW, "Skeptical engineer",
                "Candidate", "Defend the decision", Difficulty.HARD, "Pushes back hard", List.of("Clear reasoning"));
    }

    private org.mockito.stubbing.OngoingStubbing<GeneratedConfiguration> model() {
        return when(chat.prompt().system(anyString()).user(anyString()).call().entity(GeneratedConfiguration.class));
    }

    private static GenerationException failure(SimulationGenerator g) {
        return assertThrows(GenerationException.class, () -> g.generate("a prompt", "client"));
    }

    @Test
    void aValidResultIsReturned() {
        model().thenReturn(config("Defend a decision"));

        assertEquals("Defend a decision", generator().generate("a prompt", "client").title());
    }

    @Test
    void aResultThatBreaksTheLimitsIsABadGateway() {
        model().thenReturn(config(" "));

        assertEquals(HttpStatus.BAD_GATEWAY, failure(generator()).getStatus());
    }

    @Test
    void aModelErrorIsABadGatewayAndFreesTheSlot() {
        model().thenThrow(new IllegalStateException("model down"));
        SimulationGenerator g = generator(1, Duration.ofSeconds(1), Duration.ofSeconds(5));

        assertEquals(HttpStatus.BAD_GATEWAY, failure(g).getStatus());
        assertEquals(HttpStatus.BAD_GATEWAY, failure(g).getStatus());
    }

    @Test
    void aSlowModelIsAGatewayTimeout() {
        CountDownLatch release = new CountDownLatch(1);
        model().thenAnswer(i -> {
            release.await();
            return config("late");
        });

        try {
            assertEquals(HttpStatus.GATEWAY_TIMEOUT,
                    failure(generator(3, Duration.ofMillis(50), Duration.ofMillis(100))).getStatus());
        } finally {
            release.countDown();
        }
    }

    @Test
    void callsBeyondTheCapAreRejectedAsBusy() throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        model().thenAnswer(i -> {
            started.countDown();
            release.await();
            return config("first");
        });
        SimulationGenerator g = generator(1, Duration.ofMillis(50), Duration.ofSeconds(5));

        CompletableFuture<GeneratedConfiguration> first = CompletableFuture.supplyAsync(() -> g.generate("p", "client"));
        started.await(2, TimeUnit.SECONDS);
        GenerationException busy = failure(g);
        release.countDown();

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, busy.getStatus());
        assertEquals("first", first.get(2, TimeUnit.SECONDS).title());
    }
}
