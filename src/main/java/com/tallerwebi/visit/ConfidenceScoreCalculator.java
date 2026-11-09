package com.tallerwebi.visit;

/**
 * Pure function calculator for Bayesian Confidence Score:
 *
 *   Score = (v / (v + m)) * R + (m / (v + m)) * C
 *
 * where:
 *   R = average rating of the MenuItem
 *   v = number of ratings (ratingsCount)
 *   C = global average rating across all MenuItems
 *   m = minimum confidence votes parameter (configurable threshold)
 */
public final class ConfidenceScoreCalculator {

    private ConfidenceScoreCalculator() {}

    /**
     * Calculates the confidence score.
     *
     * @param averageRating       R (null if no ratings)
     * @param ratingsCount        v (must be > 0)
     * @param globalAverageRating C (global average across all reviewed items)
     * @param m                   minimum confidence votes threshold (must be > 0)
     * @return confidence score, or null if ratingsCount is 0, or any required input is null / non-positive
     */
    public static Double calculate(Double averageRating, Long ratingsCount, Double globalAverageRating, double m) {
        if (averageRating == null || ratingsCount == null || ratingsCount <= 0 || globalAverageRating == null || m <= 0) {
            return null;
        }

        double v = ratingsCount.doubleValue();
        double r = averageRating;
        double c = globalAverageRating;

        return (v / (v + m)) * r + (m / (v + m)) * c;
    }
}
