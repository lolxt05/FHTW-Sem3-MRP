package org.mrp.services;

import org.json.JSONArray;
import org.json.JSONObject;
import org.mrp.model.HttpResponse;
import org.mrp.model.Media;
import org.mrp.model.Rating;
import org.mrp.model.Session;
import org.mrp.model.User;
import org.mrp.model.enums.Genres;
import org.mrp.model.requests.LoginRequest;
import org.mrp.model.requests.UserAddRequest;
import org.mrp.repository.favorite.FavoriteManager;
import org.mrp.repository.media.MediaManager;
import org.mrp.repository.rating.RatingManager;
import org.mrp.repository.sessions.SessionManager;
import org.mrp.repository.user.UserManager;

import java.util.*;

public class UserService{
    UserManager userManager =  UserManager.getInstance();
    MediaManager mediaManager = MediaManager.getInstance();
    SessionManager sessionManager = SessionManager.getInstance();
    RatingManager ratingManager = RatingManager.getInstance();
    FavoriteManager favoriteManager = FavoriteManager.getInstance();
    RatingService ratingService = new RatingService();
    FavoriteService favoriteService = new FavoriteService();
    HttpResponse invalid = HttpResponse.message(500, "Hell nah");
    HttpResponse notFound = HttpResponse.message(404, "user not found");
    HttpResponse forbidden = HttpResponse.message(403, "not your user");
    HttpResponse nameTaken = HttpResponse.message(409, "username already taken");
    HttpResponse wrongLogin = HttpResponse.message(401, "wrong username or password");
    HttpResponse userdel = new HttpResponse(204, "");
    HttpResponse loggedOut = new HttpResponse(204, "");

    public HttpResponse add(UserAddRequest request) {
        if(userManager.get(request.getUsername()) != null){
            return nameTaken;
        }
        User user = new User(request.getUsername(), request.getPassword());
        if(userManager.add(user)){
            return new HttpResponse(201, toJson(user).toString());
        }else {
            return invalid;
        }
    }

    public HttpResponse get(UUID id) {
        User user = userManager.get(id);
        if(user == null){
            return notFound;
        }
        return new HttpResponse(200, toJson(user).toString());
    }

    public HttpResponse update(UUID id, Session session, UserAddRequest request) {
        User user = userManager.get(id);
        if(user == null){
            return notFound;
        }
        if(!id.equals(session.getUserId())){
            return forbidden;
        }
        User sameName = userManager.get(request.getUsername());
        if(sameName != null && !id.equals(sameName.getUserId())){
            return nameTaken;
        }
        User updated = new User(id, request.getUsername(), request.getPassword(), user.getAvgStars());
        if(userManager.update(id, updated)){
            return new HttpResponse(200, toJson(updated).toString());
        }else {
            return invalid;
        }
    }

    public HttpResponse remove(UUID id, Session session) {
        if(userManager.get(id) == null){
            return notFound;
        }
        if(!id.equals(session.getUserId())){
            return forbidden;
        }
        Set<UUID> affectedMedia = new HashSet<>(favoriteManager.getByUser(id));
        for (Rating rating : ratingManager.getByCreator(id)) {
            affectedMedia.add(rating.getMediaId());
        }
        Set<UUID> affectedUsers = new HashSet<>();
        for (Media media : mediaManager.getAll()) {
            if(media.getCreatorId().equals(id)){
                for (Rating rating : ratingManager.getByMedia(media.getMediaId())) {
                    affectedUsers.add(rating.getCreatorId());
                }
            }
        }
        if(!userManager.remove(id)){
            return invalid;
        }
        mediaManager.removeCachedByCreator(id);
        ratingManager.clearCache();
        sessionManager.invalidateUserSessions(id);
        for (UUID mediaId : affectedMedia) {
            ratingService.updateMediaScore(mediaId);
            favoriteService.updateFavoriteCount(mediaId);
        }
        affectedUsers.remove(id);
        for (UUID userId : affectedUsers) {
            ratingService.updateUserStars(userId);
        }
        return userdel;
    }

    public HttpResponse login(LoginRequest request) {
        User user = userManager.get(request.getUsername());
        if(user == null || !PasswordValidator.verifyPassword(request.getPassword(), user.getUserPw())){
            return wrongLogin;
        }
        Session session = sessionManager.getNewSession(user);
        JSONObject json = new JSONObject();
        json.put("token", session.getToken());
        json.put("userId", user.getUserId().toString());
        return new HttpResponse(201, json.toString());
    }

    public HttpResponse logout(Session session) {
        sessionManager.invalidateSessions(session.getToken());
        return loggedOut;
    }

    public HttpResponse getProfile(UUID id) {
        User user = userManager.get(id);
        if(user == null){
            return notFound;
        }
        List<Rating> ratings = ratingManager.getByCreator(id);
        int likesReceived = 0;
        Map<Genres, Integer> genreCount = new EnumMap<>(Genres.class);
        for (Rating rating : ratings) {
            likesReceived += rating.getLikes();
            Media media = mediaManager.get(rating.getMediaId());
            if(media != null){
                genreCount.merge(media.getGenre(), 1, Integer::sum);
            }
        }
        Genres favoriteGenre = null;
        for (Map.Entry<Genres, Integer> entry : genreCount.entrySet()) {
            if(favoriteGenre == null || entry.getValue() > genreCount.get(favoriteGenre)){
                favoriteGenre = entry.getKey();
            }
        }
        JSONObject json = toJson(user);
        json.put("ratingCount", ratings.size());
        json.put("favoriteCount", favoriteManager.getByUser(id).size());
        json.put("likesReceived", likesReceived);
        json.put("favoriteGenre", favoriteGenre == null ? JSONObject.NULL : favoriteGenre.name());
        return new HttpResponse(200, json.toString());
    }

    public HttpResponse getNameCompletions(String prefix) {
        return new HttpResponse(200, new JSONArray(userManager.getNameCompletions(prefix)).toString());
    }

    private JSONObject toJson(User user) {
        JSONObject json = new JSONObject();
        json.put("id", user.getUserId().toString());
        json.put("username", user.getUserName());
        json.put("avgStars", user.getAvgStars());
        return json;
    }
}
