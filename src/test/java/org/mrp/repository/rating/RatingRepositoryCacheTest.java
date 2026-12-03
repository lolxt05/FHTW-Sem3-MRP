package org.mrp.repository.rating;

import org.junit.jupiter.api.Test;
import org.mrp.model.Rating;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RatingRepositoryCacheTest {

    private final RatingRepositoryCache cache = new RatingRepositoryCache();

    @Test
    void findsRatingByCreatorAndMedia() {
        Rating rating = new Rating(UUID.randomUUID(), UUID.randomUUID(), 4, null);
        cache.add(rating.getRatingId(), rating);

        assertEquals(rating.getRatingId(), cache.get(rating.getCreatorId(), rating.getMediaId()).getRatingId());
        assertNull(cache.get(rating.getMediaId(), rating.getCreatorId()));
    }

    @Test
    void removeByMediaOnlyRemovesRatingsOfThatMedia() {
        UUID mediaId = UUID.randomUUID();
        Rating first = new Rating(UUID.randomUUID(), mediaId, 3, null);
        Rating second = new Rating(UUID.randomUUID(), mediaId, 5, null);
        Rating other = new Rating(UUID.randomUUID(), UUID.randomUUID(), 1, null);
        cache.add(first.getRatingId(), first);
        cache.add(second.getRatingId(), second);
        cache.add(other.getRatingId(), other);

        cache.removeByMedia(mediaId);

        assertEquals(0, cache.getByMedia(mediaId).size());
        assertNull(cache.get(first.getCreatorId(), mediaId));
        assertEquals(other.getRatingId(), cache.get(other.getRatingId()).getRatingId());
    }
}
