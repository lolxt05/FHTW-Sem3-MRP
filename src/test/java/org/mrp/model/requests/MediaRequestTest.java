package org.mrp.model.requests;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.mrp.model.enums.Genres;
import org.mrp.model.enums.MediaType;
import org.mrp.model.exceptions.ValidationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MediaRequestTest {

    private static JSONObject valid() {
        return new JSONObject()
                .put("title", "Inception")
                .put("mediaType", "movie")
                .put("releaseYear", 2010)
                .put("genre", "thriller")
                .put("minAge", 12);
    }

    @Test
    void parsesEnumsCaseInsensitiveAndAllowsMissingDescription() {
        MediaRequest request = new MediaRequest(valid());
        assertEquals(MediaType.MOVIE, request.getMediaType());
        assertEquals(Genres.THRILLER, request.getGenre());
        assertNull(request.getDescription());
    }

    @Test
    void acceptsTitleWithMaximumLength() {
        MediaRequest request = new MediaRequest(valid().put("title", "a".repeat(64)));
        assertEquals(64, request.getTitle().length());
    }

    @Test
    void rejectsTitleOverMaximumLength() {
        JSONObject json = valid().put("title", "a".repeat(65));
        assertThrows(ValidationException.class, () -> new MediaRequest(json));
    }

    @Test
    void rejectsUnknownGenre() {
        JSONObject json = valid().put("genre", "COMEDY");
        assertThrows(ValidationException.class, () -> new MediaRequest(json));
    }

    @Test
    void rejectsReleaseYearAsString() {
        JSONObject json = valid().put("releaseYear", "2010");
        assertThrows(ValidationException.class, () -> new MediaRequest(json));
    }

    @Test
    void rejectsNegativeMinAge() {
        JSONObject json = valid().put("minAge", -1);
        assertThrows(ValidationException.class, () -> new MediaRequest(json));
    }
}
