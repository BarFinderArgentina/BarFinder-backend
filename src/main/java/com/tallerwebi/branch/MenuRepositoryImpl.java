package com.tallerwebi.branch;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository("menuRepository")
public class MenuRepositoryImpl implements MenuRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Menu save(Menu menu) {
        if (menu.getId() == null) {
            entityManager.persist(menu);
            return menu;
        } else {
            return entityManager.merge(menu);
        }
    }

    @Override
    public Menu update(Menu menu) {
        return entityManager.merge(menu);
    }

    @Override
    public Optional<Menu> findById(UUID id) {
        return Optional.ofNullable(entityManager.find(Menu.class, id));
    }

    @Override
    public List<Menu> findByBranchId(UUID branchId) {
        return entityManager.createQuery(
                "SELECT DISTINCT m FROM Menu m " +
                "LEFT JOIN FETCH m.sections s " +
                "WHERE m.branch.id = :branchId " +
                "ORDER BY m.name ASC", Menu.class)
                .setParameter("branchId", branchId)
                .getResultList();
    }

    @Override
    public List<Menu> findActiveByBranchId(UUID branchId) {
        return entityManager.createQuery(
                "SELECT DISTINCT m FROM Menu m " +
                "LEFT JOIN FETCH m.sections s " +
                "WHERE m.branch.id = :branchId AND m.isActive = true " +
                "ORDER BY m.name ASC", Menu.class)
                .setParameter("branchId", branchId)
                .getResultList();
    }

    @Override
    public void deleteById(UUID id) {
        Menu menu = entityManager.find(Menu.class, id);
        if (menu != null) {
            entityManager.remove(menu);
        }
    }

    @Override
    public MenuSection saveSection(MenuSection section) {
        if (section.getId() == null) {
            entityManager.persist(section);
            return section;
        } else {
            return entityManager.merge(section);
        }
    }

    @Override
    public MenuSection updateSection(MenuSection section) {
        return entityManager.merge(section);
    }

    @Override
    public Optional<MenuSection> findSectionById(UUID sectionId) {
        return Optional.ofNullable(entityManager.find(MenuSection.class, sectionId));
    }

    @Override
    public List<MenuSection> findSectionsByMenuId(UUID menuId) {
        return entityManager.createQuery(
                "SELECT s FROM MenuSection s " +
                "WHERE s.menu.id = :menuId " +
                "ORDER BY s.orderIndex ASC, s.name ASC", MenuSection.class)
                .setParameter("menuId", menuId)
                .getResultList();
    }
}
