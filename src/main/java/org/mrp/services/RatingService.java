package org.mrp.services;

import org.json.JSONArray;
import org.json.JSONObject;
import org.mrp.model.HttpResponse;
import org.mrp.model.Media;
import org.mrp.model.Rating;
import org.mrp.model.Session;
import org.mrp.model.User;
import org.mrp.model.requests.RatingRequest;
import org.mrp.repository.media.MediaManager;
import org.mrp.repository.rating.RatingManager;
import org.mrp.repository.user.UserManager;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class RatingService {
    RatingManager ratingManager = RatingManager.getInstance();
    MediaManager mediaManager = MediaManager.getInstance();
    UserManager userManager = UserManager.getInstance();
    HttpResponse invalid = HttpResponse.message(500, "Hell nah");
    HttpResponse notFound = HttpResponse.message(404, "rating not found");
    HttpResponse userNotFound = HttpResponse.message(404, "user not found");
    HttpResponse mediaNotFound = HttpResponse.message(404, "media not found");
    HttpResponse forbidden = HttpResponse.message(403, "not your rating");
    HttpResponse ownLike = HttpResponse.message(403, "you can not like your own rating");
    HttpResponse alreadyRated = HttpResponse.message(409, "you already rated this media");
    HttpResponse alreadyLiked = HttpResponse.message(409, "you already liked this rating");
    HttpResponse ratingdel = new HttpResponse(204, "");

    public HttpResponse add(UUID mediaId, Session session, RatingRequest request) {
        if(mediaManager.get(mediaId) == null){
            return mediaNotFound;
        }
        if(ratingManager.get(session.getUserId(), mediaId) != null){
            return alreadyRated;
        }
        Rating rating = new Rating(session.getUserId(), mediaId, request.getStars(), request.getComment());
        if(ratingManager.add(rating)){
            updateScores(rating);
            return new HttpResponse(201, toJson(rating, session.getUserId()).toString());
        }else {
            return invalid;
        }
    }

    public HttpResponse get(UUID id, Session session) {
        Rating rating = ratingManager.get(id);
        if(rating == null){
            return notFound;
        }
        return new HttpResponse(200, toJson(rating, session.getUserId()).toString());
    }

    public HttpResponse getByMedia(UUID mediaId, Session session) {
        Media media = mediaManager.get(mediaId);
        if(media == null){
            return mediaNotFound;
        }
        JSONArray array = new JSONArray();
        for (Rating rating : ratingManager.getByMedia(mediaId)) {
            array.put(toJson(rating, session.getUserId()));
        }
        return new HttpResponse(200, array.toString());
    }

    public HttpResponse getByCreator(UUID userId, Session session) {
        if(userManager.get(userId) == null){
            return userNotFound;
        }
        JSONArray array = new JSONArray();
        for (Rating rating : ratingManager.getByCreator(userId)) {
            array.put(toJson(rating, session.getUserId()));
        }
        return new HttpResponse(200, array.toString());
    }

    public HttpResponse update(UUID id, Session session, RatingRequest request) {
        Rating rating = ratingManager.get(id);
        if(rating == null){
            return notFound;
        }
        if(!rating.getCreatorId().equals(session.getUserId())){
            return forbidden;
        }
        boolean commentChanged = !Objects.equals(rating.getComment(), request.getComment());
        Rating updated = new Rating(id, rating.getCreatorId(), rating.getMediaId(), request.getStars(),
                Instant.now(), rating.getLikes(), rating.isConfirmed() && !commentChanged, request.getComment());
        if(ratingManager.update(id, updated)){
            updateScores(updated);
            return new HttpResponse(200, toJson(updated, session.getUserId()).toString());
        }else {
            return invalid;
        }
    }

    public HttpResponse remove(UUID id, Session session) {
        Rating rating = ratingManager.get(id);
        if(rating == null){
            return notFound;
        }
        if(!rating.getCreatorId().equals(session.getUserId())){
            return forbidden;
        }
        if(ratingManager.remove(id)){
            updateScores(rating);
            return ratingdel;
        }else {
            return invalid;
        }
    }

    public HttpResponse confirm(UUID id, Session session) {
        Rating rating = ratingManager.get(id);
        if(rating == null){
            return notFound;
        }
        if(!rating.getCreatorId().equals(session.getUserId())){
            return forbidden;
        }
        Rating confirmed = new Rating(id, rating.getCreatorId(), rating.getMediaId(), rating.getStarRating(),
                rating.getTimestamp(), rating.getLikes(), true, rating.getComment());
        if(ratingManager.update(id, confirmed)){
            return new HttpResponse(200, toJson(confirmed, session.getUserId()).toString());
        }else {
            return invalid;
        }
    }

    public HttpResponse like(UUID id, Session session) {
        Rating rating = ratingManager.get(id);
        if(rating == null){
            return notFound;
        }
        if(rating.getCreatorId().equals(session.getUserId())){
            return ownLike;
        }
        if(ratingManager.hasLiked(session.getUserId(), id)){
            return alreadyLiked;
        }
        if(ratingManager.addLike(session.getUserId(), id)){
            return new HttpResponse(200, toJson(ratingManager.get(id), session.getUserId()).toString());
        }else {
            return invalid;
        }
    }

    public void updateMediaScore(UUID mediaId) {
        Media media = mediaManager.get(mediaId);
        if(media == null){
            return;
        }
        media.setAvgScore(RatingCalculator.average(ratingManager.getByMedia(mediaId)));
        mediaManager.update(mediaId, media);
    }

    public void updateUserStars(UUID userId) {
        User user = userManager.get(userId);
        if(user == null){
            return;
        }
        user.setAvgStars(RatingCalculator.average(ratingManager.getByCreator(userId)));
        userManager.update(userId, user);
    }

    private void updateScores(Rating rating) {
        updateMediaScore(rating.getMediaId());
        updateUserStars(rating.getCreatorId());
    }

    static JSONObject toJson(Rating rating, UUID viewerId) {
        boolean visible = rating.isConfirmed() || rating.getCreatorId().equals(viewerId);
        JSONObject json = new JSONObject();
        json.put("id", rating.getRatingId().toString());
        json.put("creatorId", rating.getCreatorId().toString());
        json.put("mediaId", rating.getMediaId().toString());
        json.put("stars", rating.getStarRating());
        json.put("comment", visible && rating.getComment() != null ? rating.getComment() : JSONObject.NULL);
        json.put("confirmed", rating.isConfirmed());
        json.put("likes", rating.getLikes());
        json.put("timestamp", rating.getTimestamp().toString());
        return json;
    }
}
