package com.example.reframe.simulation;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.example.reframe.simulation.exceptions.GenerationException;

// Limits how often one client can generate, and how often everyone together can in a day.
// shortcut: counts live in memory, so they reset on restart and are not shared between instances, use Redis then.
@Component
public class GenerationLimiter {

    private final Clock clock;
    private final int perMinute;
    private final int perHour;
    private final int perDay;
    private final Map<String, Deque<Instant>> calls = new ConcurrentHashMap<>();
    private LocalDate day;
    private int dayCount;

    @Autowired
    public GenerationLimiter(@Value("${app.generate.per-minute:5}") int perMinute,
            @Value("${app.generate.per-hour:30}") int perHour,
            @Value("${app.generate.per-day:200}") int perDay) {
        this(Clock.systemUTC(), perMinute, perHour, perDay);
    }

    GenerationLimiter(Clock clock, int perMinute, int perHour, int perDay) {
        this.clock = clock;
        this.perMinute = perMinute;
        this.perHour = perHour;
        this.perDay = perDay;
    }

    // Counts one call for the client, or throws 429 with the seconds to wait.
    public synchronized void check(String client) {
        Instant now = clock.instant();
        LocalDate today = LocalDate.ofInstant(now, clock.getZone());
        if (!today.equals(day)) {
            day = today;
            dayCount = 0;
        }
        if (dayCount >= perDay) {
            long wait = Duration.between(now, today.plusDays(1).atStartOfDay(clock.getZone()).toInstant()).toSeconds();
            throw tooMany("Today's limit for generating simulations has been reached. Try again tomorrow.", wait);
        }

        Deque<Instant> times = calls.computeIfAbsent(client, k -> new ArrayDeque<>());
        while (!times.isEmpty() && times.peekFirst().isBefore(now.minus(Duration.ofHours(1)))) {
            times.removeFirst();
        }
        if (times.size() >= perHour) {
            throw tooMany("Too many requests. Try again later.", wait(times, now, Duration.ofHours(1), perHour));
        }
        long lastMinute = times.stream().filter(t -> !t.isBefore(now.minus(Duration.ofMinutes(1)))).count();
        if (lastMinute >= perMinute) {
            throw tooMany("Too many requests. Wait a moment and try again.",
                    wait(times, now, Duration.ofMinutes(1), perMinute));
        }
        times.addLast(now);
        dayCount++;
    }

    // Seconds until the oldest call inside the window falls out of it.
    private static long wait(Deque<Instant> times, Instant now, Duration window, int limit) {
        Instant[] all = times.toArray(new Instant[0]);
        Instant blocking = null;
        int inWindow = 0;
        for (int i = all.length - 1; i >= 0; i--) {
            if (all[i].isBefore(now.minus(window))) {
                break;
            }
            inWindow++;
            if (inWindow == limit) {
                blocking = all[i];
            }
        }
        return Math.max(1, Duration.between(now, blocking.plus(window)).toSeconds() + 1);
    }

    private static GenerationException tooMany(String message, long seconds) {
        return new GenerationException(HttpStatus.TOO_MANY_REQUESTS, message, seconds);
    }
}
