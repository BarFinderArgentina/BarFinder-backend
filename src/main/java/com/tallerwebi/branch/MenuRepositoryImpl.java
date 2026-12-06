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
        Menu menu = entityManager.find(Menu.class, id);
        if (menu != null && Boolean.TRUE.equals(menu.getDeleted())) {
            return Optional.empty();
        }
        return Optional.ofNullable(menu);
    }

    @Override
    public List<Menu> findByBranchId(UUID branchId) {
        return entityManager.createQuery(
                "SELECT DISTINCT m FROM Menu m " +
                "LEFT JOIN FETCH m.sections s " +
                "WHERE m.branch.id = :branchId AND m.deleted = false " +
                "ORDER BY m.name ASC", Menu.class)
                .setParameter("branchId", branchId)
                .getResultList();
    }

    @Override
    public List<Menu> findActiveByBranchId(UUID branchId) {
        return entityManager.createQuery(
                "SELECT DISTINCT m FROM Menu m " +
                "LEFT JOIN FETCH m.sections s " +
                "WHERE m.branch.id = :branchId AND m.isActive = true AND m.deleted = false " +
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
        MenuSection section = entityManager.find(MenuSection.class, sectionId);
        if (section != null && section.getMenu() != null && Boolean.TRUE.equals(section.getMenu().getDeleted())) {
            return Optional.empty();
        }
        return Optional.ofNullable(section);
    }

    @Override
    public List<MenuSection> findSectionsByMenuId(UUID menuId) {
        return entityManager.createQuery(
                "SELECT s FROM MenuSection s " +
                "WHERE s.menu.id = :menuId AND s.menu.deleted = false " +
                "ORDER BY s.orderIndex ASC, s.name ASC", MenuSection.class)
                .setParameter("menuId", menuId)
                .getResultList();
    }

    @Override
    public void deleteSection(MenuSection section) {
        MenuSection managed = entityManager.contains(section) ? section : entityManager.merge(section);
        entityManager.remove(managed);
    }

    @Override
    public MenuItem saveItem(MenuItem item) {
        if (item.getId() == null) {
            entityManager.persist(item);
            return item;
        } else {
            return entityManager.merge(item);
        }
    }

    @Override
    public MenuItem updateItem(MenuItem item) {
        return entityManager.merge(item);
    }

    @Override
    public Optional<MenuItem> findItemById(UUID itemId) {
        return Optional.ofNullable(entityManager.find(MenuItem.class, itemId));
    }

    @Override
    public Optional<MenuItem> findItemBySectionAndProduct(UUID sectionId, UUID productId) {
        List<MenuItem> items = entityManager.createQuery(
                "SELECT i FROM MenuItem i WHERE i.menuSection.id = :sectionId AND i.product.id = :productId",
                MenuItem.class)
                .setParameter("sectionId", sectionId)
                .setParameter("productId", productId)
                .getResultList();
        return items.isEmpty() ? Optional.empty() : Optional.of(items.get(0));
    }
}
