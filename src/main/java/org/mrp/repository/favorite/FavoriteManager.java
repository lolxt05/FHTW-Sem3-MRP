package org.mrp.repository.favorite;

import java.util.List;
import java.util.UUID;

public class FavoriteManager implements FavoriteRepository {
    private final FavoriteRepositoryDB DB;

    private static FavoriteManager instance = null;

    private FavoriteManager() {
        this.DB = new FavoriteRepositoryDB();
    }

    public static synchronized FavoriteManager getInstance() {
        if (instance == null)
            instance = new FavoriteManager();
        return instance;
    }

    @Override
    public boolean add(UUID userId, UUID mediaId) {
        return DB.add(userId, mediaId);
    }

    @Override
    public boolean remove(UUID userId, UUID mediaId) {
        return DB.remove(userId, mediaId);
    }

    @Override
    public boolean exists(UUID userId, UUID mediaId) {
        return DB.exists(userId, mediaId);
    }

    @Override
    public List<UUID> getByUser(UUID userId) {
        return DB.getByUser(userId);
    }

    @Override
    public int countByMedia(UUID mediaId) {
        return DB.countByMedia(mediaId);
    }
}
