package com.tallerwebi.visit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ConfidenceScoreCalculatorTest {

    @Test
    @DisplayName("Paso 16: Con ratingsCount = 0 retorna null")
    void testCalculate_ZeroRatingsCount_ReturnsNull() {
        Double score = ConfidenceScoreCalculator.calculate(null, 0L, 4.2, 15.0);
        assertNull(score);

        score = ConfidenceScoreCalculator.calculate(5.0, 0L, 4.2, 15.0);
        assertNull(score);
    }

    @Test
    @DisplayName("Con averageRating null o globalAverageRating null retorna null")
    void testCalculate_NullInputs_ReturnsNull() {
        assertNull(ConfidenceScoreCalculator.calculate(null, 5L, 4.2, 15.0));
        assertNull(ConfidenceScoreCalculator.calculate(4.5, 5L, null, 15.0));
        assertNull(ConfidenceScoreCalculator.calculate(4.5, null, 4.2, 15.0));
        assertNull(ConfidenceScoreCalculator.calculate(4.5, 5L, 4.2, 0.0));
        assertNull(ConfidenceScoreCalculator.calculate(4.5, 5L, 4.2, -1.0));
    }

    @Test
    @DisplayName("Paso 29: Fórmula Bayesiana genera exactamente el valor esperado")
    void testCalculate_FormulaExactValue() {
        // R = 5.0, v = 2, C = 4.2, m = 15
        // Score = (2 / (2 + 15)) * 5.0 + (15 / (2 + 15)) * 4.2
        // Score = (2/17) * 5.0 + (15/17) * 4.2 = 10/17 + 63/17 = 73/17 = 4.294117647...
        Double score = ConfidenceScoreCalculator.calculate(5.0, 2L, 4.2, 15.0);
        assertNotNull(score);
        double expected = 73.0 / 17.0;
        assertEquals(expected, score, 0.0001);
    }

    @Test
    @DisplayName("Paso 29: Con v grande, el score se acerca a R (averageRating)")
    void testCalculate_LargeV_ApproachesR() {
        double R = 4.8;
        long largeV = 50000L;
        double C = 3.5;
        double m = 15.0;

        Double score = ConfidenceScoreCalculator.calculate(R, largeV, C, m);
        assertNotNull(score);
        assertEquals(R, score, 0.001);
    }

    @Test
    @DisplayName("Paso 29: Con v pequeño, el score se acerca más a C (promedio global)")
    void testCalculate_SmallV_ApproachesC() {
        double R = 5.0;
        long smallV = 1L;
        double C = 3.5;
        double m = 15.0;

        // Score = (1/16)*5.0 + (15/16)*3.5 = 0.3125 + 3.28125 = 3.59375
        Double score = ConfidenceScoreCalculator.calculate(R, smallV, C, m);
        assertNotNull(score);
        assertEquals(3.59375, score, 0.0001);
        // Distancia a C (0.09375) es mucho menor que distancia a R (1.40625)
        assertTrue(Math.abs(score - C) < Math.abs(score - R));
    }

    @Test
    @DisplayName("Paso 30: Caso de Negocio — Producto A (5.0 con 2 ratings) vs Producto B (4.9 con 300 ratings)")
    void testCalculate_BusinessCaseComparison() {
        double C = 4.2;
        double m = 15.0;

        // Producto A: R = 5.0, v = 2
        Double scoreA = ConfidenceScoreCalculator.calculate(5.0, 2L, C, m);
        assertNotNull(scoreA);

        // Producto B: R = 4.9, v = 300
        Double scoreB = ConfidenceScoreCalculator.calculate(4.9, 300L, C, m);
        assertNotNull(scoreB);

        // Score A: 73 / 17 ≈ 4.294
        // Score B: (300/315)*4.9 + (15/315)*4.2 = (1470 + 63)/315 = 1533 / 315 ≈ 4.8667
        assertEquals(4.2941, scoreA, 0.001);
        assertEquals(4.8667, scoreB, 0.001);

        // Producto B (muchas opiniones consistentes) debe tener mayor confianza que Producto A (pocas opiniones)
        assertTrue(scoreB > scoreA, "Producto B con 300 opiniones debe superar en confianza a Producto A con 2 opiniones");
    }
}
