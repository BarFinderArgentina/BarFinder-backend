package com.tallerwebi.search;

import java.text.Normalizer;
import java.util.*;

/**
 * Centralized search token normalizer.
 * Provides consistent Unicode diacritics removal, casing, punctuation replacement,
 * and whitespace collapsing across the backend engine.
 */
public final class SearchNormalizer {

    private SearchNormalizer() {
        // utility class
    }

    /**
     * Normalizes a text token:
     * 1. Trim
     * 2. Unicode NFD normalization
     * 3. Diacritics / accent removal (\p{M})
     * 4. Lowercase with Locale.ROOT
     * 5. Replace punctuation & separators with single space
     * 6. Collapse multiple whitespace and trim
     */
    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            return "";
        }

        // 1 & 2: Unicode NFD and remove diacritics
        String nfd = Normalizer.normalize(trimmed, Normalizer.Form.NFD);
        String noAccents = nfd.replaceAll("\\p{M}", "");

        // 3: Lowercase with invariant locale
        String lower = noAccents.toLowerCase(Locale.ROOT);

        // 4: Replace punctuation and non-alphanumeric characters with spaces
        String noPunct = lower.replaceAll("[^a-z0-9\\s]", " ");

        // 5: Collapse multiple spaces into one and trim
        return noPunct.replaceAll("\\s+", " ").trim();
    }

    /**
     * Normalizes a list of search tokens, filters out blank terms,
     * and deduplicates preserving deterministic encounter order.
     */
    public static List<String> normalizeAndDeduplicate(List<String> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> uniqueTokens = new LinkedHashSet<>();
        for (String item : items) {
            String normalized = normalize(item);
            if (!normalized.isEmpty()) {
                uniqueTokens.add(normalized);
            }
        }
        return new ArrayList<>(uniqueTokens);
    }
}
