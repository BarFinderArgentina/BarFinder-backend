package com.tallerwebi.search;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MatchTypeTest {

    @Test
    @DisplayName("Paso 7 & 39: Detección exacta de EXACT, PREFIX y PARTIAL")
    void testDetermine_MatchTypes() {
        // EXACT
        assertEquals(MatchType.EXACT, MatchType.determine("negroni", "negroni"));

        // PREFIX
        assertEquals(MatchType.PREFIX, MatchType.determine("negroni clasico", "negroni"));
        assertEquals(MatchType.PREFIX, MatchType.determine("hamburguesa doble con queso", "hamburguesa"));

        // PARTIAL
        assertEquals(MatchType.PARTIAL, MatchType.determine("coctel estilo negroni", "negroni"));
        assertEquals(MatchType.PARTIAL, MatchType.determine("papas fritas con cheddar", "cheddar"));

        // NO MATCH
        assertNull(MatchType.determine("mojito", "negroni"));
        assertNull(MatchType.determine("cerveza ipa", "burger"));
        assertNull(MatchType.determine(null, "negroni"));
        assertNull(MatchType.determine("negroni", null));
    }

    @Test
    @DisplayName("Paso 14: Prioridad estricta EXACT > PREFIX > PARTIAL en orden natural de enum")
    void testMatchType_PriorityOrder() {
        assertTrue(MatchType.EXACT.compareTo(MatchType.PREFIX) < 0, "EXACT debe tener mayor prioridad (menor ordinal) que PREFIX");
        assertTrue(MatchType.PREFIX.compareTo(MatchType.PARTIAL) < 0, "PREFIX debe tener mayor prioridad que PARTIAL");
        assertTrue(MatchType.EXACT.compareTo(MatchType.PARTIAL) < 0, "EXACT debe tener mayor prioridad que PARTIAL");
    }
}
