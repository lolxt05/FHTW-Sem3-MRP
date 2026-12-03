package org.mrp.model.requests;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.mrp.model.exceptions.ValidationException;

import static org.junit.jupiter.api.Assertions.assertThrows;

class LoginRequestTest {

    @Test
    void rejectsMissingPassword() {
        JSONObject json = new JSONObject("{\"username\":\"anna\"}");
        assertThrows(ValidationException.class, () -> new LoginRequest(json));
    }

    @Test
    void rejectsPasswordThatIsNotAString() {
        JSONObject json = new JSONObject("{\"username\":\"anna\",\"password\":123}");
        assertThrows(ValidationException.class, () -> new LoginRequest(json));
    }
}
