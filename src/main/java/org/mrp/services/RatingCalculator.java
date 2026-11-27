package org.mrp.services;

import org.mrp.model.Rating;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class RatingCalculator {

    public static float average(List<Rating> ratings) {
        if (ratings == null || ratings.isEmpty()) {
            return 0;
        }
        int sum = 0;
        for (Rating rating : ratings) {
            sum += rating.getStarRating();
        }
        return BigDecimal.valueOf(sum)
                .divide(BigDecimal.valueOf(ratings.size()), 2, RoundingMode.HALF_UP)
                .floatValue();
    }
}
