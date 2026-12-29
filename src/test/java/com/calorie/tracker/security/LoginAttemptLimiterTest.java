package com.calorie.tracker.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Tag("unit")
@Tag("security")
class LoginAttemptLimiterTest {

    private static final Instant START = Instant.parse("2026-01-15T10:00:00Z");
    private static final String ADDRESS = "203.0.113.7";

    private final Clock clock = mock(Clock.class);
    private final LoginAttemptLimiter limiter = new LoginAttemptLimiter(clock);

    @BeforeEach
    void setUp() {
        when(clock.instant()).thenReturn(START);
    }

    @Test
    void shouldBlockOnlyTheAddressThatReachesTheLimit() {
        fail(LoginAttemptLimiter.MAX_FAILURES - 1);
        assertThat(limiter.isBlocked(ADDRESS)).isFalse();

        fail(1);
        assertThat(limiter.isBlocked(ADDRESS)).isTrue();
        assertThat(limiter.isBlocked("203.0.113.8")).isFalse();
    }

    @Test
    void shouldUnblockWhenWindowEnds() {
        fail(LoginAttemptLimiter.MAX_FAILURES);

        when(clock.instant()).thenReturn(START.plus(LoginAttemptLimiter.WINDOW).minusMillis(1));
        assertThat(limiter.isBlocked(ADDRESS)).isTrue();

        when(clock.instant()).thenReturn(START.plus(LoginAttemptLimiter.WINDOW));
        assertThat(limiter.isBlocked(ADDRESS)).isFalse();

        fail(1);
        assertThat(limiter.isBlocked(ADDRESS)).isFalse();
    }

    private void fail(int times) {
        for (int i = 0; i < times; i++) {
            limiter.recordFailure(ADDRESS);
        }
    }
}
