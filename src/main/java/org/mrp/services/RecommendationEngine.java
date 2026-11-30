package org.mrp.services;

import org.mrp.model.Media;
import org.mrp.model.enums.RecommendationType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class RecommendationEngine {

    public static List<Media> recommend(List<Media> liked, Set<UUID> rated, List<Media> candidates,
                                        RecommendationType type, int limit) {
        Map<UUID, Integer> scores = new HashMap<>();
        List<Media> result = new ArrayList<>();
        for (Media candidate : candidates) {
            if (rated.contains(candidate.getMediaId())) {
                continue;
            }
            int score = 0;
            for (Media like : liked) {
                score += score(like, candidate, type);
            }
            if (score > 0) {
                scores.put(candidate.getMediaId(), score);
                result.add(candidate);
            }
        }
        result.sort(Comparator.comparing((Media media) -> scores.get(media.getMediaId())).reversed()
                .thenComparing(Media::getAvgScore, Comparator.reverseOrder())
                .thenComparing(Media::getMediaTitle));
        return new ArrayList<>(result.subList(0, Math.min(limit, result.size())));
    }

    static int score(Media liked, Media candidate, RecommendationType type) {
        int score = liked.getGenre() == candidate.getGenre() ? 1 : 0;
        if (type == RecommendationType.CONTENT) {
            score += liked.getMediaType() == candidate.getMediaType() ? 1 : 0;
            score += liked.getMinAge() == candidate.getMinAge() ? 1 : 0;
        }
        return score;
    }
}
