package org.mrp.services;

import org.json.JSONArray;
import org.mrp.model.HttpResponse;
import org.mrp.model.Media;
import org.mrp.model.Rating;
import org.mrp.model.Session;
import org.mrp.model.enums.RecommendationType;
import org.mrp.model.exceptions.ValidationException;
import org.mrp.repository.media.MediaManager;
import org.mrp.repository.rating.RatingManager;
import org.mrp.repository.user.UserManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class RecommendationService {
    private static final int GOOD_RATING = 4;
    private static final int LIMIT = 10;

    UserManager userManager = UserManager.getInstance();
    MediaManager mediaManager = MediaManager.getInstance();
    RatingManager ratingManager = RatingManager.getInstance();
    HttpResponse notFound = HttpResponse.message(404, "user not found");
    HttpResponse forbidden = HttpResponse.message(403, "not your user");

    public HttpResponse get(UUID userId, Session session, String type) {
        if(userManager.get(userId) == null){
            return notFound;
        }
        if(!userId.equals(session.getUserId())){
            return forbidden;
        }
        List<Media> liked = new ArrayList<>();
        Set<UUID> rated = new HashSet<>();
        for (Rating rating : ratingManager.getByCreator(userId)) {
            rated.add(rating.getMediaId());
            if(rating.getStarRating() >= GOOD_RATING){
                Media media = mediaManager.get(rating.getMediaId());
                if(media != null){
                    liked.add(media);
                }
            }
        }
        JSONArray array = new JSONArray();
        for (Media media : RecommendationEngine.recommend(liked, rated, mediaManager.getAll(), parseType(type), LIMIT)) {
            array.put(MediaService.toJson(media));
        }
        return new HttpResponse(200, array.toString());
    }

    private static RecommendationType parseType(String type) {
        if(type == null){
            return RecommendationType.GENRE;
        }
        try {
            return RecommendationType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("type must be genre or content");
        }
    }
}
