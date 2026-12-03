package org.mrp.repository.media;

import org.junit.jupiter.api.Test;
import org.mrp.model.Media;
import org.mrp.model.enums.Genres;
import org.mrp.model.enums.MediaType;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class MediaRepositoryCacheTest {

    private final MediaRepositoryCache cache = new MediaRepositoryCache();

    private static Media media(UUID creatorId) {
        return new Media("title_" + UUID.randomUUID(), null, MediaType.MOVIE, creatorId, 2000, Genres.ACTION, 0);
    }

    @Test
    void removeByCreatorKeepsMediaOfOtherCreators() {
        UUID creatorId = UUID.randomUUID();
        Media own = media(creatorId);
        Media foreign = media(UUID.randomUUID());
        cache.add(own.getMediaId(), own);
        cache.add(foreign.getMediaId(), foreign);

        cache.removeByCreator(creatorId);

        assertNull(cache.get(own.getMediaId()));
        assertNull(cache.get(own.getMediaTitle()));
        assertNotNull(cache.get(foreign.getMediaId()));
    }
}
