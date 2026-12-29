package com.example.reframe.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import com.example.reframe.simulation.exceptions.GenerationException;

class GenerationLimiterTest {

    private static class MutableClock extends Clock {
        Instant now = Instant.parse("2026-12-28T10:00:00Z");

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    private final MutableClock clock = new MutableClock();

    @Test
    void aClientOverTheMinuteLimitWaitsAndThenRecovers() {
        GenerationLimiter limiter = new GenerationLimiter(clock, 2, 100, 100);
        limiter.check("a");
        limiter.check("a");

        GenerationException e = assertThrows(GenerationException.class, () -> limiter.check("a"));
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, e.getStatus());
        assertTrue(e.getRetryAfterSeconds() >= 1 && e.getRetryAfterSeconds() <= 61);

        clock.now = clock.now.plus(Duration.ofSeconds(61));
        assertDoesNotThrow(() -> limiter.check("a"));
    }

    @Test
    void clientsAreCountedSeparately() {
        GenerationLimiter limiter = new GenerationLimiter(clock, 1, 100, 100);
        limiter.check("a");

        assertDoesNotThrow(() -> limiter.check("b"));
        assertThrows(GenerationException.class, () -> limiter.check("a"));
    }

    @Test
    void theHourLimitHoldsEvenWhenTheMinuteLimitIsFree() {
        GenerationLimiter limiter = new GenerationLimiter(clock, 100, 3, 100);
        for (int i = 0; i < 3; i++) {
            limiter.check("a");
            clock.now = clock.now.plus(Duration.ofMinutes(5));
        }

        assertThrows(GenerationException.class, () -> limiter.check("a"));
        clock.now = clock.now.plus(Duration.ofHours(1));
        assertDoesNotThrow(() -> limiter.check("a"));
    }

    @Test
    void theDailyLimitIsSharedAndResetsAtMidnightUtc() {
        GenerationLimiter limiter = new GenerationLimiter(clock, 100, 100, 2);
        limiter.check("a");
        limiter.check("b");

        GenerationException e = assertThrows(GenerationException.class, () -> limiter.check("c"));
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, e.getStatus());
        assertEquals(14 * 3600, e.getRetryAfterSeconds());

        clock.now = Instant.parse("2026-12-29T00:00:01Z");
        assertDoesNotThrow(() -> limiter.check("c"));
    }
}
