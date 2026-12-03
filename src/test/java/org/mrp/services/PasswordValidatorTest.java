package org.mrp.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordValidatorTest {

    @Test
    void acceptsPasswordWithAllRequiredCharacters() {
        assertTrue(PasswordValidator.isValidPassword("Passw0rd!"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Pa0!", "password0!", "PASSWORD0!", "Password!!", "Password00", "Pass w0rd!"})
    void rejectsPasswordThatMissesARule(String password) {
        assertFalse(PasswordValidator.isValidPassword(password));
    }

    @Test
    void rejectsNullPassword() {
        assertFalse(PasswordValidator.isValidPassword(null));
    }

    @Test
    void rejectsPasswordLongerThanBcryptLimit() {
        assertFalse(PasswordValidator.isValidPassword("Aa0!" + "a".repeat(69)));
    }

    @Test
    void hashIsNotThePlainPasswordAndCanBeVerified() {
        String hash = PasswordValidator.hashPassword("Passw0rd!");
        assertNotEquals("Passw0rd!", hash);
        assertTrue(PasswordValidator.verifyPassword("Passw0rd!", hash));
    }

    @Test
    void verifyRejectsWrongPassword() {
        String hash = PasswordValidator.hashPassword("Passw0rd!");
        assertFalse(PasswordValidator.verifyPassword("Wrong0rd!", hash));
    }
}
