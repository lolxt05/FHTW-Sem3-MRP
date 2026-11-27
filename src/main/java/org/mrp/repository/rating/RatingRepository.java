package org.mrp.repository.rating;

import org.mrp.model.Rating;
import org.mrp.repository.Repository;

import java.util.List;
import java.util.UUID;

public interface RatingRepository extends Repository<UUID, Rating> {
    public boolean add(UUID key, Rating value);
    public Rating get(UUID key);
    public Rating get(UUID creatorId, UUID mediaId);
    public List<Rating> getByMedia(UUID mediaId);
    public List<Rating> getByCreator(UUID creatorId);
    public boolean update(UUID key, Rating Value);
    public boolean remove(UUID key);
}
