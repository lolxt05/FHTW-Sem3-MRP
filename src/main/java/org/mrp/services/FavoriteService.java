package org.mrp.services;

import org.json.JSONObject;
import org.mrp.model.HttpResponse;
import org.mrp.model.Media;
import org.mrp.model.Session;
import org.mrp.repository.favorite.FavoriteManager;
import org.mrp.repository.media.MediaManager;

import java.util.UUID;

public class FavoriteService {
    FavoriteManager favoriteManager = FavoriteManager.getInstance();
    MediaManager mediaManager = MediaManager.getInstance();
    HttpResponse invalid = HttpResponse.message(500, "Hell nah");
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
        updateFavoriteCount(media);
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
        updateFavoriteCount(media);
        return favdel;
    }

    private void updateFavoriteCount(Media media) {
        media.setFavoriteCount(favoriteManager.countByMedia(media.getMediaId()));
        mediaManager.update(media.getMediaId(), media);
    }

    private JSONObject toJson(Media media) {
        JSONObject json = new JSONObject();
        json.put("mediaId", media.getMediaId().toString());
        json.put("favoriteCount", media.getFavoriteCount());
        return json;
    }
}
