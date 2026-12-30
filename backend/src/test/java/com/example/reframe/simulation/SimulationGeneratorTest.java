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
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;

import com.example.reframe.simulation.exceptions.GenerationException;
import com.google.genai.errors.ClientException;
import com.google.genai.errors.ServerException;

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

    @Test
    void aTimedOutCallKeepsItsSlotUntilItReallyEnds() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger running = new AtomicInteger();
        AtomicInteger peak = new AtomicInteger();
        model().thenAnswer(i -> {
            peak.accumulateAndGet(running.incrementAndGet(), Math::max);
            try {
                release.await();
            } finally {
                running.decrementAndGet();
            }
            return config("done");
        });
        SimulationGenerator g = generator(1, Duration.ofMillis(50), Duration.ofMillis(100));

        assertEquals(HttpStatus.GATEWAY_TIMEOUT, failure(g).getStatus());
        // The first call is still running, so the only slot is still taken.
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, failure(g).getStatus());
        assertEquals(1, peak.get());

        release.countDown();
        long until = System.currentTimeMillis() + 2000;
        GeneratedConfiguration result = null;
        while (result == null && System.currentTimeMillis() < until) {
            try {
                result = g.generate("p", "client");
            } catch (GenerationException busy) {
                Thread.sleep(20);
            }
        }
        assertEquals("done", result.title());
    }

    @Test
    void googleOverloadIsAServiceUnavailableWithRetryAfter() {
        model().thenThrow(new ServerException(503, "UNAVAILABLE", "This model is currently experiencing high demand."));

        GenerationException e = failure(generator());

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, e.getStatus());
        assertEquals("Gemini is busy right now. Try again in a moment.", e.getMessage());
        assertEquals(5L, e.getRetryAfterSeconds());
    }

    @Test
    void googleQuotaIsATooManyRequestsWithRetryAfter() {
        model().thenThrow(new ClientException(429, "RESOURCE_EXHAUSTED", "Quota exceeded."));

        GenerationException e = failure(generator());

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, e.getStatus());
        assertEquals(60L, e.getRetryAfterSeconds());
    }

    @Test
    void otherGoogleErrorsKeepTheGenericMessage() {
        model().thenThrow(new ClientException(402, "FAILED_PRECONDITION", "Prepayment credits are depleted."));

        GenerationException e = failure(generator());

        assertEquals(HttpStatus.BAD_GATEWAY, e.getStatus());
        assertEquals("The simulation could not be generated. Try again.", e.getMessage());
    }
}
