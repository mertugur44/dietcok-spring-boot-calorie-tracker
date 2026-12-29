package com.calorie.tracker.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Blocks a client address after too many failed logins. Failures are counted per address and not per username, so
 * nobody can lock another user's account, and a successful login does not reset the count.
 */
class LoginAttemptLimiter {

    static final int MAX_FAILURES = 10;
    static final Duration WINDOW = Duration.ofMinutes(15);

    private record Failures(int count, Instant windowEnd) {
    }

    private final Map<String, Failures> failuresByAddress = new ConcurrentHashMap<>();
    private final Clock clock;

    LoginAttemptLimiter(Clock clock) {
        this.clock = clock;
    }

    boolean isBlocked(String address) {
        Failures failures = failuresByAddress.get(address);
        return failures != null && failures.count() >= MAX_FAILURES && !isExpired(failures);
    }

    void recordFailure(String address) {
        failuresByAddress.values().removeIf(this::isExpired);
        failuresByAddress.merge(address, new Failures(1, clock.instant().plus(WINDOW)),
                (current, first) -> new Failures(current.count() + 1, current.windowEnd()));
    }

    private boolean isExpired(Failures failures) {
        return !clock.instant().isBefore(failures.windowEnd());
    }
}
