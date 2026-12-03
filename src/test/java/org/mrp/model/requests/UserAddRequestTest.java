package org.mrp.model.requests;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.mrp.model.exceptions.ValidationException;
import org.mrp.services.PasswordValidator;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserAddRequestTest {

    @Test
    void storesBcryptHashInsteadOfPlainPassword() {
        UserAddRequest request = new UserAddRequest(new JSONObject("{\"username\":\"anna\",\"password\":\"Passw0rd!\"}"));
        assertTrue(PasswordValidator.verifyPassword("Passw0rd!", request.getPassword()));
    }

    @Test
    void rejectsUnknownField() {
        JSONObject json = new JSONObject("{\"username\":\"anna\",\"password\":\"Passw0rd!\",\"admin\":true}");
        assertThrows(ValidationException.class, () -> new UserAddRequest(json));
    }

    @Test
    void rejectsBlankUsername() {
        JSONObject json = new JSONObject("{\"username\":\"  \",\"password\":\"Passw0rd!\"}");
        assertThrows(ValidationException.class, () -> new UserAddRequest(json));
    }

    @Test
    void rejectsWeakPassword() {
        JSONObject json = new JSONObject("{\"username\":\"anna\",\"password\":\"password\"}");
        assertThrows(ValidationException.class, () -> new UserAddRequest(json));
    }
}
