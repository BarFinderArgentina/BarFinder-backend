package com.tallerwebi.search;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SearchNormalizerTest {

    @Test
    @DisplayName("Paso 3 & 34: Trim, minúsculas y eliminación de diacríticos/tildes")
    void testNormalize_AccentsAndCasing() {
        assertEquals("negroni", SearchNormalizer.normalize(" Negróni "));
        assertEquals("hamburguesa", SearchNormalizer.normalize("HAMBURGUESA"));
        assertEquals("negroni", SearchNormalizer.normalize("  NEGRÓNI  "));
        assertEquals("cafe con leche", SearchNormalizer.normalize("  Café   con   Léche  "));
    }

    @Test
    @DisplayName("Paso 3 & 34: Reemplazo de puntuación y separadores por espacios simples")
    void testNormalize_PunctuationAndSeparators() {
        assertEquals("gin tonic", SearchNormalizer.normalize("Gin-Tonic"));
        assertEquals("jack daniel s", SearchNormalizer.normalize("Jack Daniel's"));
        assertEquals("coca cola zero", SearchNormalizer.normalize("Coca-Cola / Zero!"));
    }

    @Test
    @DisplayName("Paso 8: Términos multipalabra se conservan como un solo token")
    void testNormalize_MultiwordTerms() {
        assertEquals("hamburguesa doble", SearchNormalizer.normalize("  Hamburguesa   Doble  "));
        assertEquals("papas con cheddar bacon", SearchNormalizer.normalize("Papas con Cheddar & Bacon"));
    }

    @Test
    @DisplayName("Paso 4 & 35: Deduplicación inteligente de tokens equivalentes tras normalización")
    void testNormalizeAndDeduplicate_Duplicates() {
        List<String> input = List.of("Negroni", " negróni ", "NEGRONI", "Hamburguesa");
        List<String> result = SearchNormalizer.normalizeAndDeduplicate(input);

        assertEquals(2, result.size());
        assertEquals("negroni", result.get(0));
        assertEquals("hamburguesa", result.get(1));
    }

    @Test
    @DisplayName("Valores nulos, vacíos o solo espacios retornan cadena vacía o lista vacía")
    void testNormalize_NullAndBlank() {
        assertEquals("", SearchNormalizer.normalize(null));
        assertEquals("", SearchNormalizer.normalize("   "));
        assertEquals("", SearchNormalizer.normalize("---"));

        assertTrue(SearchNormalizer.normalizeAndDeduplicate(null).isEmpty());
        assertTrue(SearchNormalizer.normalizeAndDeduplicate(List.of("   ", "")).isEmpty());
    }
}
