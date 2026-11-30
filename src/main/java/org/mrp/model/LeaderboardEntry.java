package org.mrp.model;

import lombok.Data;

import java.util.UUID;

@Data
public class LeaderboardEntry {
    private final UUID userId;
    private final String userName;
    private final int ratingCount;
}
