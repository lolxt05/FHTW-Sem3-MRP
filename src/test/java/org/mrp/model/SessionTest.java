package org.mrp.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessionTest {

    @Test
    void newSessionIsNotExpired() {
        assertFalse(new Session(UUID.randomUUID(), Duration.ofMinutes(30)).isExpired());
    }

    @Test
    void sessionExpiresAfterTtl() throws InterruptedException {
        Session session = new Session(UUID.randomUUID(), Duration.ofMillis(1));
        Thread.sleep(10);
        assertTrue(session.isExpired());
    }

    @Test
    void refreshMovesExpiryForward() throws InterruptedException {
        Session session = new Session(UUID.randomUUID(), Duration.ofMinutes(30));
        var before = session.getExpiresAt();
        Thread.sleep(5);
        session.refresh();
        assertTrue(session.getExpiresAt().isAfter(before));
    }

    @Test
    void rejectsZeroTtl() {
        assertThrows(IllegalArgumentException.class, () -> new Session(UUID.randomUUID(), Duration.ZERO));
    }

    @Test
    void everySessionGetsADifferentToken() {
        UUID userId = UUID.randomUUID();
        assertNotEquals(new Session(userId, Duration.ofMinutes(1)).getToken(), new Session(userId, Duration.ofMinutes(1)).getToken());
    }
}
