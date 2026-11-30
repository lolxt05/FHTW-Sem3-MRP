package org.mrp.services;

import org.json.JSONArray;
import org.json.JSONObject;
import org.mrp.model.HttpResponse;
import org.mrp.model.LeaderboardEntry;
import org.mrp.repository.rating.RatingManager;

import java.util.List;

public class LeaderboardService {
    private static final int LIMIT = 10;

    RatingManager ratingManager = RatingManager.getInstance();

    public HttpResponse get() {
        List<LeaderboardEntry> entries = ratingManager.getLeaderboard(LIMIT);
        JSONArray array = new JSONArray();
        for (int i = 0; i < entries.size(); i++) {
            array.put(toJson(entries.get(i), i + 1));
        }
        return new HttpResponse(200, array.toString());
    }

    private JSONObject toJson(LeaderboardEntry entry, int rank) {
        JSONObject json = new JSONObject();
        json.put("rank", rank);
        json.put("userId", entry.getUserId().toString());
        json.put("username", entry.getUserName());
        json.put("ratingCount", entry.getRatingCount());
        return json;
    }
}
