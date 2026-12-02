package org.mrp.repository.rating;

import org.mrp.model.LeaderboardEntry;
import org.mrp.model.Rating;

import java.util.List;
import java.util.UUID;

public class RatingManager implements RatingRepository {
    private final RatingRepositoryCache cache;
    private final RatingRepositoryDB DB;

    private static RatingManager instance = null;

    private RatingManager() {
        this.cache = new RatingRepositoryCache();
        this.DB = new RatingRepositoryDB();
    }

    public static synchronized RatingManager getInstance() {
        if (instance == null)
            instance = new RatingManager();
        return instance;
    }

    @Override
    public boolean add(UUID key, Rating value) {
        return DB.add(key, value) && cache.add(key, value);
    }

    public boolean add(Rating value) {
        return DB.add(value.getRatingId(), value) && cache.add(value.getRatingId(), value);
    }

    @Override
    public Rating get(UUID key) {
        Rating rating = cache.get(key);
        if(rating != null) {
            return rating;
        }
        return DB.get(key);
    }

    @Override
    public Rating get(UUID creatorId, UUID mediaId) {
        Rating rating = cache.get(creatorId, mediaId);

        if(rating != null) {
            return rating;
        }

        rating = DB.get(creatorId, mediaId);

        return rating;
    }

    @Override
    public List<Rating> getByMedia(UUID mediaId) {
        return DB.getByMedia(mediaId);
    }

    @Override
    public List<Rating> getByCreator(UUID creatorId) {
        return DB.getByCreator(creatorId);
    }

    @Override
    public boolean update(UUID key, Rating Value) {
        return DB.update(key, Value) && cache.update(key, Value);
    }

    @Override
    public boolean remove(UUID key) {
        return DB.remove(key) && cache.remove(key);
    }

    public boolean addLike(UUID userId, UUID ratingId) {
        return DB.addLike(userId, ratingId) && cache.remove(ratingId);
    }

    public boolean hasLiked(UUID userId, UUID ratingId) {
        return DB.hasLiked(userId, ratingId);
    }

    public int countLikes(UUID ratingId) {
        return DB.countLikes(ratingId);
    }

    public void removeCachedByMedia(UUID mediaId) {
        cache.removeByMedia(mediaId);
    }

    public void clearCache() {
        cache.clear();
    }

    public List<LeaderboardEntry> getLeaderboard(int limit) {
        return DB.getLeaderboard(limit);
    }
}
