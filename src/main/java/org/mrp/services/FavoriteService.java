package org.mrp.services;

import org.json.JSONArray;
import org.json.JSONObject;
import org.mrp.model.HttpResponse;
import org.mrp.model.Media;
import org.mrp.model.Session;
import org.mrp.repository.favorite.FavoriteManager;
import org.mrp.repository.media.MediaManager;
import org.mrp.repository.user.UserManager;

import java.util.UUID;

public class FavoriteService {
    FavoriteManager favoriteManager = FavoriteManager.getInstance();
    MediaManager mediaManager = MediaManager.getInstance();
    UserManager userManager = UserManager.getInstance();
    HttpResponse invalid = HttpResponse.message(500, "Hell nah");
    HttpResponse userNotFound = HttpResponse.message(404, "user not found");
    HttpResponse mediaNotFound = HttpResponse.message(404, "media not found");
    HttpResponse notFavorite = HttpResponse.message(404, "media is not a favorite");
    HttpResponse alreadyFavorite = HttpResponse.message(409, "media is already a favorite");
    HttpResponse favdel = new HttpResponse(204, "");

    public HttpResponse mark(UUID mediaId, Session session) {
        Media media = mediaManager.get(mediaId);
        if(media == null){
            return mediaNotFound;
        }
        if(favoriteManager.exists(session.getUserId(), mediaId)){
            return alreadyFavorite;
        }
        if(!favoriteManager.add(session.getUserId(), mediaId)){
            return invalid;
        }
        updateFavoriteCount(mediaId);
        return new HttpResponse(201, toJson(media).toString());
    }

    public HttpResponse unmark(UUID mediaId, Session session) {
        Media media = mediaManager.get(mediaId);
        if(media == null){
            return mediaNotFound;
        }
        if(!favoriteManager.exists(session.getUserId(), mediaId)){
            return notFavorite;
        }
        if(!favoriteManager.remove(session.getUserId(), mediaId)){
            return invalid;
        }
        updateFavoriteCount(mediaId);
        return favdel;
    }

    public HttpResponse getByUser(UUID userId) {
        if(userManager.get(userId) == null){
            return userNotFound;
        }
        JSONArray array = new JSONArray();
        for (UUID mediaId : favoriteManager.getByUser(userId)) {
            Media media = mediaManager.get(mediaId);
            if(media != null){
                array.put(MediaService.toJson(media));
            }
        }
        return new HttpResponse(200, array.toString());
    }

    public void updateFavoriteCount(UUID mediaId) {
        Media media = mediaManager.get(mediaId);
        if(media == null){
            return;
        }
        media.setFavoriteCount(favoriteManager.countByMedia(mediaId));
        mediaManager.update(mediaId, media);
    }

    private JSONObject toJson(Media media) {
        JSONObject json = new JSONObject();
        json.put("mediaId", media.getMediaId().toString());
        json.put("favoriteCount", media.getFavoriteCount());
        return json;
    }
}
