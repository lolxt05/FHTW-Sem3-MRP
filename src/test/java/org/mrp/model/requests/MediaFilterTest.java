package org.mrp.model.requests;

import org.junit.jupiter.api.Test;
import org.mrp.model.enums.Genres;
import org.mrp.model.enums.MediaType;
import org.mrp.model.exceptions.ValidationException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MediaFilterTest {

    @Test
    void emptyFilterSortsByTitleAndHasNoConditions() {
        MediaFilter filter = new MediaFilter(Map.of());
        assertEquals("title", filter.getSortBy());
        assertNull(filter.getGenre());
        assertNull(filter.getRating());
    }

    @Test
    void parsesAllParameters() {
        MediaFilter filter = new MediaFilter(Map.of(
                "title", "inc", "genre", "horror", "mediaType", "game",
                "releaseYear", "2010", "ageRestriction", "16", "rating", "3.5", "sortBy", "score"));
        assertEquals(Genres.HORROR, filter.getGenre());
        assertEquals(MediaType.GAME, filter.getMediaType());
        assertEquals(2010, filter.getReleaseYear());
        assertEquals(16, filter.getAgeRestriction());
        assertEquals(3.5f, filter.getRating());
    }

    @Test
    void rejectsSortByOutsideWhitelist() {
        assertThrows(ValidationException.class, () -> new MediaFilter(Map.of("sortBy", "media_title; DROP TABLE media")));
    }

    @Test
    void rejectsUnknownParameter() {
        assertThrows(ValidationException.class, () -> new MediaFilter(Map.of("creator", "x")));
    }

    @Test
    void rejectsRatingThatIsNotANumber() {
        assertThrows(ValidationException.class, () -> new MediaFilter(Map.of("rating", "NaN")));
    }

    @Test
    void rejectsUnknownMediaType() {
        assertThrows(ValidationException.class, () -> new MediaFilter(Map.of("mediaType", "BOOK")));
    }
}
