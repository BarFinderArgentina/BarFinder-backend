package com.tallerwebi.search;

import com.tallerwebi.branch.MenuItem;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.time.Clock;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Repository("searchRepository")
public class SearchRepositoryImpl implements SearchRepository {

    @PersistenceContext
    private EntityManager entityManager;

    private Clock clock = Clock.systemDefaultZone();

    void setClock(Clock clock) {
        this.clock = clock != null ? clock : Clock.systemDefaultZone();
    }

    @Override
    public List<UUID> findCandidateBranchIdsMatchingAllTerms(List<String> normalizedTokens) {
        if (normalizedTokens == null || normalizedTokens.isEmpty()) {
            return Collections.emptyList();
        }

        LocalTime now = LocalTime.now(clock);
        StringBuilder jpql = new StringBuilder("SELECT b.id FROM Branch b WHERE b.deleted = false AND ");
        for (int i = 0; i < normalizedTokens.size(); i++) {
            if (i > 0) {
                jpql.append(" AND ");
            }
            jpql.append("EXISTS (SELECT 1 FROM MenuItem mi").append(i)
                .append(" JOIN mi").append(i).append(".product p").append(i)
                .append(" JOIN mi").append(i).append(".menuSection ms").append(i)
                .append(" JOIN ms").append(i).append(".menu m").append(i)
                .append(" WHERE m").append(i).append(".branch = b")
                .append(" AND m").append(i).append(".isActive = true")
                .append(" AND m").append(i).append(".deleted = false")
                .append(" AND (m").append(i).append(".startTime IS NULL OR m").append(i).append(".endTime IS NULL")
                .append(" OR (m").append(i).append(".startTime < m").append(i).append(".endTime")
                .append(" AND :now >= m").append(i).append(".startTime AND :now <= m").append(i).append(".endTime)")
                .append(" OR (m").append(i).append(".startTime >= m").append(i).append(".endTime")
                .append(" AND (:now >= m").append(i).append(".startTime OR :now <= m").append(i).append(".endTime)))")
                .append(" AND mi").append(i).append(".active = true")
                .append(" AND mi").append(i).append(".available = true")
                .append(" AND mi").append(i).append(".outOfStock = false")
                .append(" AND p").append(i).append(".deleted = false")
                .append(" AND p").append(i).append(".normalizedName LIKE :pattern").append(i)
                .append(")");
        }

        var query = entityManager.createQuery(jpql.toString(), UUID.class);
        query.setParameter("now", now);
        for (int i = 0; i < normalizedTokens.size(); i++) {
            query.setParameter("pattern" + i, "%" + normalizedTokens.get(i) + "%");
        }

        return query.getResultList();
    }

    @Override
    public List<MenuItem> findCandidateMenuItemsForBranches(List<UUID> branchIds, List<String> normalizedTokens) {
        if (branchIds == null || branchIds.isEmpty() || normalizedTokens == null || normalizedTokens.isEmpty()) {
            return Collections.emptyList();
        }

        LocalTime now = LocalTime.now(clock);
        StringBuilder jpql = new StringBuilder(
            "SELECT DISTINCT mi FROM MenuItem mi " +
            "JOIN FETCH mi.product p " +
            "JOIN FETCH mi.menuSection ms " +
            "JOIN FETCH ms.menu m " +
            "JOIN FETCH m.branch b " +
            "LEFT JOIN FETCH b.address a " +
            "WHERE m.branch.id IN (:branchIds) " +
            "AND m.isActive = true AND m.deleted = false AND b.deleted = false AND p.deleted = false " +
            "AND (m.startTime IS NULL OR m.endTime IS NULL " +
            "OR (m.startTime < m.endTime AND :now >= m.startTime AND :now <= m.endTime) " +
            "OR (m.startTime >= m.endTime AND (:now >= m.startTime OR :now <= m.endTime))) " +
            "AND mi.active = true AND mi.available = true AND mi.outOfStock = false AND ("
        );

        for (int i = 0; i < normalizedTokens.size(); i++) {
            if (i > 0) {
                jpql.append(" OR ");
            }
            jpql.append("p.normalizedName LIKE :pattern").append(i);
        }
        jpql.append(")");

        var query = entityManager.createQuery(jpql.toString(), MenuItem.class);
        query.setParameter("branchIds", branchIds);
        query.setParameter("now", now);
        for (int i = 0; i < normalizedTokens.size(); i++) {
            query.setParameter("pattern" + i, "%" + normalizedTokens.get(i) + "%");
        }

        return query.getResultList();
    }
}
