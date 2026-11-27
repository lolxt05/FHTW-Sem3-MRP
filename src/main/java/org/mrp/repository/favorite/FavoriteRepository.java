package org.mrp.repository.favorite;

import java.util.List;
import java.util.UUID;

public interface FavoriteRepository {
    public boolean add(UUID userId, UUID mediaId);
    public boolean remove(UUID userId, UUID mediaId);
    public boolean exists(UUID userId, UUID mediaId);
    public List<UUID> getByUser(UUID userId);
    public int countByMedia(UUID mediaId);
}
