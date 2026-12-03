package org.mrp.model.requests;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mrp.model.exceptions.ValidationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RatingRequestTest {

    @ParameterizedTest
    @ValueSource(ints = {1, 5})
    void acceptsStarsAtTheBorders(int stars) {
        RatingRequest request = new RatingRequest(new JSONObject().put("stars", stars));
        assertEquals(stars, request.getStars());
        assertNull(request.getComment());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 6})
    void rejectsStarsOutsideOneToFive(int stars) {
        JSONObject json = new JSONObject().put("stars", stars);
        assertThrows(ValidationException.class, () -> new RatingRequest(json));
    }

    @Test
    void rejectsCommentOverMaximumLength() {
        JSONObject json = new JSONObject().put("stars", 3).put("comment", "a".repeat(257));
        assertThrows(ValidationException.class, () -> new RatingRequest(json));
    }

    @Test
    void rejectsMissingStars() {
        JSONObject json = new JSONObject().put("comment", "nice");
        assertThrows(ValidationException.class, () -> new RatingRequest(json));
    }
}
