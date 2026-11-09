package com.tallerwebi.search;

import com.tallerwebi.branch.MenuItem;

import java.util.List;
import java.util.UUID;

public interface SearchRepository {

    /**
     * Finds IDs of branches that have at least one eligible MenuItem
     * (active, available, not out of stock) matching EVERY search token.
     *
     * @param normalizedTokens normalized search terms
     * @return List of matching Branch UUIDs
     */
    List<UUID> findCandidateBranchIdsMatchingAllTerms(List<String> normalizedTokens);

    /**
     * Finds all eligible MenuItems belonging to candidate branches that match
     * any of the search tokens. Eagerly fetches Product, Branch, and Address.
     *
     * @param branchIds candidate Branch UUIDs
     * @param normalizedTokens normalized search terms
     * @return List of candidate MenuItems
     */
    List<MenuItem> findCandidateMenuItemsForBranches(List<UUID> branchIds, List<String> normalizedTokens);
}
