package org.mrp.model.requests;

import lombok.Data;
import org.json.JSONObject;
import org.mrp.model.exceptions.ValidationException;

import java.util.Set;

@Data
public final class RatingRequest {

    int stars;
    String comment;
    private static final Set<String> ALLOWED_FIELDS = Set.of("stars", "comment");


    public RatingRequest(JSONObject json) {
        RequestFields.checkAllowed(json, ALLOWED_FIELDS);
        this.stars = RequestFields.requireInt(json,"stars");
        if (stars < 1 || stars > 5)
            throw new ValidationException("stars must be 1-5");

        if (json.has("comment") && !json.isNull("comment")) {
            this.comment = RequestFields.requireString(json,"comment");
            if (comment.length() > 256)
                throw new ValidationException("comment must be max 256 characters");
        }
    }
}
