package org.mrp.model.requests;

import lombok.Data;
import org.mrp.model.enums.Genres;
import org.mrp.model.enums.MediaType;
import org.mrp.model.exceptions.ValidationException;

import java.util.Map;
import java.util.Set;

@Data
public final class MediaFilter {

    String title;
    Genres genre;
    MediaType mediaType;
    Integer releaseYear;
    Integer ageRestriction;
    Float rating;
    String sortBy;
    private static final Set<String> ALLOWED_FIELDS = Set.of("title", "genre", "mediaType", "releaseYear", "ageRestriction", "rating", "sortBy");
    private static final Set<String> SORT_FIELDS = Set.of("title", "year", "score");


    public MediaFilter(Map<String, String> params) {
        RequestFields.checkAllowed(params.keySet(), ALLOWED_FIELDS);
        this.title = params.get("title");

        if (params.containsKey("genre")) {
            try {
                this.genre = Genres.valueOf(params.get("genre").toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new ValidationException("genre must be ACTION, HORROR or THRILLER");
            }
        }

        if (params.containsKey("mediaType")) {
            try {
                this.mediaType = MediaType.valueOf(params.get("mediaType").toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new ValidationException("mediaType must be MOVIE, SERIES or GAME");
            }
        }

        if (params.containsKey("releaseYear")) {
            this.releaseYear = RequestFields.parseInt(params.get("releaseYear"), "releaseYear");
        }

        if (params.containsKey("ageRestriction")) {
            this.ageRestriction = RequestFields.parseInt(params.get("ageRestriction"), "ageRestriction");
            if (ageRestriction < 0 || ageRestriction > 99)
                throw new ValidationException("ageRestriction must be 0-99");
        }

        if (params.containsKey("rating")) {
            this.rating = RequestFields.parseFloat(params.get("rating"), "rating");
            if (rating < 0 || rating > 5)
                throw new ValidationException("rating must be 0-5");
        }

        this.sortBy = params.getOrDefault("sortBy", "title");
        if (!SORT_FIELDS.contains(sortBy))
            throw new ValidationException("sortBy must be title, year or score");
    }
}
