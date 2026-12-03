package org.mrp.services;

import org.junit.jupiter.api.Test;
import org.mrp.model.Rating;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RatingCalculatorTest {

    private static Rating rating(int stars) {
        return new Rating(UUID.randomUUID(), UUID.randomUUID(), stars, null);
    }

    @Test
    void averageOfNoRatingsIsZero() {
        assertEquals(0f, RatingCalculator.average(List.of()));
    }

    @Test
    void averageOfNullIsZero() {
        assertEquals(0f, RatingCalculator.average(null));
    }

    @Test
    void averageOfOneRatingIsItsStars() {
        assertEquals(4f, RatingCalculator.average(List.of(rating(4))));
    }

    @Test
    void averageOfSeveralRatings() {
        assertEquals(3f, RatingCalculator.average(List.of(rating(1), rating(3), rating(5))));
    }

    @Test
    void averageIsRoundedToTwoDecimals() {
        assertEquals(1.67f, RatingCalculator.average(List.of(rating(1), rating(2), rating(2))));
    }
}
