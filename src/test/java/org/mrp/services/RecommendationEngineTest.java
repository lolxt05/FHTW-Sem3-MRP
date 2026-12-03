package org.mrp.services;

import org.junit.jupiter.api.Test;
import org.mrp.model.Media;
import org.mrp.model.enums.Genres;
import org.mrp.model.enums.MediaType;
import org.mrp.model.enums.RecommendationType;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecommendationEngineTest {

    private static Media media(String title, MediaType type, Genres genre, int minAge, float score) {
        return new Media(UUID.randomUUID(), title, null, type, UUID.randomUUID(), 2000, genre, minAge, score, 0);
    }

    @Test
    void genreRecommendationOnlyContainsLikedGenres() {
        Media liked = media("Liked", MediaType.MOVIE, Genres.HORROR, 16, 5);
        Media horror = media("Horror", MediaType.GAME, Genres.HORROR, 18, 3);
        Media action = media("Action", MediaType.MOVIE, Genres.ACTION, 16, 5);

        List<Media> result = RecommendationEngine.recommend(List.of(liked), Set.of(liked.getMediaId()),
                List.of(liked, horror, action), RecommendationType.GENRE, 10);

        assertEquals(List.of(horror), result);
    }

    @Test
    void alreadyRatedMediaIsNeverRecommended() {
        Media liked = media("Liked", MediaType.MOVIE, Genres.HORROR, 16, 5);
        Media rated = media("Rated", MediaType.MOVIE, Genres.HORROR, 16, 5);

        List<Media> result = RecommendationEngine.recommend(List.of(liked), Set.of(liked.getMediaId(), rated.getMediaId()),
                List.of(liked, rated), RecommendationType.GENRE, 10);

        assertTrue(result.isEmpty());
    }

    @Test
    void emptyHistoryGivesNoRecommendations() {
        Media candidate = media("Candidate", MediaType.MOVIE, Genres.ACTION, 0, 5);

        List<Media> result = RecommendationEngine.recommend(List.of(), Set.of(),
                List.of(candidate), RecommendationType.CONTENT, 10);

        assertTrue(result.isEmpty());
    }

    @Test
    void contentRecommendationPrefersMoreMatchingFields() {
        Media liked = media("Liked", MediaType.SERIES, Genres.THRILLER, 12, 5);
        Media genreOnly = media("GenreOnly", MediaType.GAME, Genres.THRILLER, 18, 5);
        Media allMatch = media("AllMatch", MediaType.SERIES, Genres.THRILLER, 12, 1);

        List<Media> result = RecommendationEngine.recommend(List.of(liked), Set.of(liked.getMediaId()),
                List.of(genreOnly, allMatch), RecommendationType.CONTENT, 10);

        assertEquals(List.of(allMatch, genreOnly), result);
    }

    @Test
    void equalScoresAreSortedByAverageScore() {
        Media liked = media("Liked", MediaType.MOVIE, Genres.ACTION, 0, 5);
        Media low = media("Low", MediaType.MOVIE, Genres.ACTION, 0, 2);
        Media high = media("High", MediaType.MOVIE, Genres.ACTION, 0, 4.5f);

        List<Media> result = RecommendationEngine.recommend(List.of(liked), Set.of(liked.getMediaId()),
                List.of(low, high), RecommendationType.GENRE, 10);

        assertEquals(List.of(high, low), result);
    }

    @Test
    void resultIsCutToLimit() {
        Media liked = media("Liked", MediaType.MOVIE, Genres.ACTION, 0, 5);
        List<Media> candidates = List.of(
                media("A", MediaType.MOVIE, Genres.ACTION, 0, 1),
                media("B", MediaType.MOVIE, Genres.ACTION, 0, 2),
                media("C", MediaType.MOVIE, Genres.ACTION, 0, 3));

        List<Media> result = RecommendationEngine.recommend(List.of(liked), Set.of(), candidates, RecommendationType.GENRE, 2);

        assertEquals(2, result.size());
    }

    @Test
    void contentScoreCountsGenreTypeAndAge() {
        Media liked = media("Liked", MediaType.GAME, Genres.HORROR, 18, 5);
        Media same = media("Same", MediaType.GAME, Genres.HORROR, 18, 5);

        assertEquals(3, RecommendationEngine.score(liked, same, RecommendationType.CONTENT));
        assertEquals(1, RecommendationEngine.score(liked, same, RecommendationType.GENRE));
    }
}
