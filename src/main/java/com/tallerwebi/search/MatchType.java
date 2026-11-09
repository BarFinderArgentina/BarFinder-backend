package com.tallerwebi.search;

/**
 * Matching quality tiers for search token evaluation:
 * EXACT > PREFIX > PARTIAL
 */
public enum MatchType {
    EXACT,
    PREFIX,
    PARTIAL;

    /**
     * Determines the MatchType between a normalized product name and a normalized query term.
     *
     * @param normalizedProductName normalized product name
     * @param normalizedQueryTerm normalized search token
     * @return MatchType or null if there is no match
     */
    public static MatchType determine(String normalizedProductName, String normalizedQueryTerm) {
        if (normalizedProductName == null || normalizedQueryTerm == null) {
            return null;
        }

        String prod = normalizedProductName.trim();
        String term = normalizedQueryTerm.trim();

        if (prod.isEmpty() || term.isEmpty()) {
            return null;
        }

        if (prod.equals(term)) {
            return EXACT;
        }

        if (prod.startsWith(term + " ") || (prod.startsWith(term) && prod.length() > term.length())) {
            return PREFIX;
        }

        if (prod.contains(term)) {
            return PARTIAL;
        }

        return null;
    }
}
