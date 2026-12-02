package org.mrp.repository.rating;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.mrp.model.Rating;

import java.util.List;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class RatingRepositoryCache implements RatingRepository {

    private static final TreeMap<String, UUID> uuidPairCache = new TreeMap<>();

    private static final Cache<UUID, Rating> uuidCache = Caffeine.newBuilder().expireAfterWrite(100, TimeUnit.MINUTES).maximumSize(10000).build();

    @Override
    public boolean add(UUID key, Rating rating) {

        if(uuidCache.getIfPresent(key) != null) {
            return false;
        }

        uuidCache.put(key, rating);
        uuidPairCache.put(pairKey(rating.getCreatorId(), rating.getMediaId()), key);
        return true;
    }

    @Override
    public Rating get(UUID uuid) {
        return uuidCache.getIfPresent(uuid);
    }

    @Override
    public Rating get(UUID creatorId, UUID mediaId) {
        UUID uuid = uuidPairCache.get(pairKey(creatorId, mediaId));
        if(uuid == null) {
            return null;
        }
        return uuidCache.getIfPresent(uuid);
    }

    @Override
    public List<Rating> getByMedia(UUID mediaId) {
        return uuidCache.asMap().values().stream()
                .filter(rating -> rating.getMediaId().equals(mediaId))
                .toList();
    }

    @Override
    public List<Rating> getByCreator(UUID creatorId) {
        return uuidCache.asMap().values().stream()
                .filter(rating -> rating.getCreatorId().equals(creatorId))
                .toList();
    }

    @Override
    public boolean update(UUID key, Rating value) {
        uuidPairCache.values().remove(key);
        uuidCache.put(key, value);
        uuidPairCache.put(pairKey(value.getCreatorId(), value.getMediaId()), key);
        return true;
    }

    @Override
    public boolean remove(UUID key) {
        uuidPairCache.values().remove(key);
        uuidCache.invalidate(key);
        return true;
    }

    public void removeByMedia(UUID mediaId) {
        for (Rating rating : List.copyOf(uuidCache.asMap().values())) {
            if (rating.getMediaId().equals(mediaId)) {
                remove(rating.getRatingId());
            }
        }
    }

    public void clear() {
        uuidPairCache.clear();
        uuidCache.invalidateAll();
    }

    private static String pairKey(UUID creatorId, UUID mediaId) {
        return creatorId + ":" + mediaId;
    }
}
