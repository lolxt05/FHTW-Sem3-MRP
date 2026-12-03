package org.mrp.repository.sessions;

import org.junit.jupiter.api.Test;
import org.mrp.model.Session;
import org.mrp.model.User;
import org.mrp.model.exceptions.SessionTokenInvalid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SessionManagerTest {

    private final SessionManager sessionManager = SessionManager.getInstance();

    private static User user() {
        return new User("user", "hash");
    }

    @Test
    void returnsSessionForValidToken() {
        User user = user();
        Session session = sessionManager.getNewSession(user);
        assertEquals(user.getUserId(), sessionManager.getSession(session.getToken()).getUserId());
    }

    @Test
    void unknownTokenThrows() {
        assertThrows(SessionTokenInvalid.class, () -> sessionManager.getSession("not-a-token"));
    }

    @Test
    void invalidatedTokenThrows() {
        Session session = sessionManager.getNewSession(user());
        sessionManager.invalidateSessions(session.getToken());
        assertThrows(SessionTokenInvalid.class, () -> sessionManager.getSession(session.getToken()));
    }

    @Test
    void invalidateUserSessionsRemovesOnlyThatUser() {
        User user = user();
        User other = user();
        Session first = sessionManager.getNewSession(user);
        Session second = sessionManager.getNewSession(user);
        Session foreign = sessionManager.getNewSession(other);

        sessionManager.invalidateUserSessions(user.getUserId());

        assertThrows(SessionTokenInvalid.class, () -> sessionManager.getSession(first.getToken()));
        assertThrows(SessionTokenInvalid.class, () -> sessionManager.getSession(second.getToken()));
        assertEquals(other.getUserId(), sessionManager.getSession(foreign.getToken()).getUserId());
    }
}
