package org.mrp.repository.user;

import org.junit.jupiter.api.Test;
import org.mrp.model.User;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserRepositoryCacheTest {

    private final UserRepositoryCache cache = new UserRepositoryCache();

    private static String name() {
        return "user_" + UUID.randomUUID();
    }

    @Test
    void addingSameUserTwiceFails() {
        User user = new User(name(), "hash");
        assertTrue(cache.add(user.getUserId(), user));
        assertFalse(cache.add(user.getUserId(), user));
    }

    @Test
    void updateMovesNameLookupToNewName() {
        User user = new User(name(), "hash");
        cache.add(user.getUserId(), user);
        String oldName = user.getUserName();
        User renamed = new User(user.getUserId(), name(), "hash", 0);

        cache.update(user.getUserId(), renamed);

        assertNull(cache.get(oldName));
        assertEquals(user.getUserId(), cache.get(renamed.getUserName()).getUserId());
    }

    @Test
    void removeClearsIdAndNameLookup() {
        User user = new User(name(), "hash");
        cache.add(user.getUserId(), user);

        cache.remove(user.getUserId());

        assertNull(cache.get(user.getUserId()));
        assertNull(cache.get(user.getUserName()));
    }
}
