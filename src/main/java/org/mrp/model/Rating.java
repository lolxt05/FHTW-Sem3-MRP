package org.mrp.model;

import lombok.Data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class Rating {
    private final UUID ratingId;
    private final UUID creatorId;
    private final UUID mediaId;
    private int starRating;
    private Instant timestamp;
    private int likes;
    private List<UUID> likesIds;
    private boolean confirmed;
    private String comment;

    public Rating(UUID creatorId, UUID mediaId, int starRating, String comment) {
        this.ratingId = UUID.randomUUID();
        this.creatorId = creatorId;
        this.mediaId = mediaId;
        this.starRating = starRating;
        this.timestamp = Instant.now();
        this.likes = 0;
        this.likesIds = new ArrayList<>();
        this.confirmed = false;
        this.comment = comment;
    }
    public Rating(UUID ratingId, UUID creatorId, UUID mediaId, int starRating, Instant timestamp,
                  int likes, boolean confirmed, String comment) {
        this.ratingId = ratingId;
        this.creatorId = creatorId;
        this.mediaId = mediaId;
        this.starRating = starRating;
        this.timestamp = timestamp;
        this.likes = likes;
        this.likesIds = new ArrayList<>();
        this.confirmed = confirmed;
        this.comment = comment;
    }
}
