package com.tallerwebi.branch;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MenuRepository {
    Menu save(Menu menu);
    Menu update(Menu menu);
    Optional<Menu> findById(UUID id);
    List<Menu> findByBranchId(UUID branchId);
    List<Menu> findActiveByBranchId(UUID branchId);
    void deleteById(UUID id);

    MenuSection saveSection(MenuSection section);
    MenuSection updateSection(MenuSection section);
    Optional<MenuSection> findSectionById(UUID sectionId);
    List<MenuSection> findSectionsByMenuId(UUID menuId);
    void deleteSection(MenuSection section);

    MenuItem saveItem(MenuItem item);
    MenuItem updateItem(MenuItem item);
    Optional<MenuItem> findItemById(UUID itemId);
    Optional<MenuItem> findItemBySectionAndProduct(UUID sectionId, UUID productId);
}
