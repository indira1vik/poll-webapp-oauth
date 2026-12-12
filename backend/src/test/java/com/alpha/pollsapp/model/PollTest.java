package com.alpha.pollsapp.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;

class PollTest {
    private final User creator = new User("github", "123", "Test User", "test@example.com");

    @Test
    void pollWithoutClosingDateIsNeverClosed() {
        Poll poll = new Poll(creator, "Favorite language?", null);

        assertThat(poll.isClosed(Instant.parse("2099-01-01T00:00:00Z"))).isFalse();
    }

    @Test
    void pollBeforeClosingDateIsOpen() {
        Instant closesAt = Instant.parse("2026-12-10T12:00:00Z");
        Instant now = Instant.parse("2026-12-06T12:00:00Z");   // 4 days before closing
        Poll poll = new Poll(creator, "Favorite language?", closesAt);

        assertThat(poll.isClosed(now)).isFalse();
    }

    @Test
    void pollAfterClosingDateIsClosed() {
        Instant closesAt = Instant.parse("2026-12-10T12:00:00Z");
        Instant now = Instant.parse("2026-12-11T12:00:00Z");   // 1 day after closing
        Poll poll = new Poll(creator, "Favorite language?", closesAt);

        assertThat(poll.isClosed(now)).isTrue();
    }

    @Test
    void pollIsClosedExactlyAtClosingTime() {
        Instant closesAt = Instant.parse("2026-12-10T12:00:00Z");
        Poll poll = new Poll(creator, "Favorite language?", closesAt);

        assertThat(poll.isClosed(closesAt)).isTrue();
    }
}
