package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.*;
import com.tallerwebi.product.Product;
import com.tallerwebi.product.ProductRepository;
import com.tallerwebi.shared.exception.ConflictException;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.user.User;
import com.tallerwebi.visit.ReviewRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("menuService")
@Transactional
public class MenuServiceImpl implements MenuService {

    private final MenuRepository menuRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;

    @Autowired
    public MenuServiceImpl(MenuRepository menuRepository,
                           BranchRepository branchRepository,
                           ProductRepository productRepository,
                           ReviewRepository reviewRepository) {
        this.menuRepository = menuRepository;
        this.branchRepository = branchRepository;
        this.productRepository = productRepository;
        this.reviewRepository = reviewRepository;
    }

    @Override
    public MenuDTO createMenu(UUID branchId, CreateMenuRequestDTO request) {
        Branch branch = branchRepository.findById(branchId);
        if (branch == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + branchId);
        }
        assertCurrentUserManagesBranch(branch);

        Menu menu = Menu.builder()
                .name(request.getName().trim())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .branch(branch)
                .build();

        Menu saved = menuRepository.save(menu);
        return mapToMenuDTO(saved);
    }

    @Override
    public MenuSectionDTO addSection(UUID branchId, UUID menuId, CreateMenuSectionRequestDTO request) {
        Branch branch = branchRepository.findById(branchId);
        if (branch == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + branchId);
        }
        assertCurrentUserManagesBranch(branch);

        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found with ID: " + menuId));

        if (menu.getBranch() == null || !menu.getBranch().getId().equals(branchId)) {
            throw new ResourceNotFoundException("Menu with ID " + menuId + " does not belong to branch " + branchId);
        }

        if (Boolean.TRUE.equals(menu.getDeleted())) {
            throw new ResourceNotFoundException("Menu not found with ID: " + menuId);
        }

        MenuSection section = MenuSection.builder()
                .name(request.getName().trim())
                .orderIndex(request.getOrderIndex() != null ? request.getOrderIndex() : 0)
                .menu(menu)
                .build();

        MenuSection saved = menuRepository.saveSection(section);
        if (menu.getSections() != null) {
            menu.getSections().add(saved);
        }
        return mapToSectionDTO(saved);
    }

    @Override
    public MenuDTO updateMenu(UUID branchId, UUID menuId, UpdateMenuRequestDTO request) {
        Branch branch = branchRepository.findById(branchId);
        if (branch == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + branchId);
        }
        assertCurrentUserManagesBranch(branch);

        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found with ID: " + menuId));

        if (menu.getBranch() == null || !menu.getBranch().getId().equals(branchId)) {
            throw new ResourceNotFoundException("Menu with ID " + menuId + " does not belong to branch " + branchId);
        }

        if (Boolean.TRUE.equals(menu.getDeleted())) {
            throw new ResourceNotFoundException("Menu not found with ID: " + menuId);
        }

        menu.setName(request.getName().trim());
        if (request.getIsActive() != null) {
            menu.setIsActive(request.getIsActive());
        }
        menu.setStartTime(request.getStartTime());
        menu.setEndTime(request.getEndTime());

        Menu saved = menuRepository.update(menu);
        return mapToMenuDTO(saved);
    }

    @Override
    public void deleteMenu(UUID branchId, UUID menuId) {
        Branch branch = branchRepository.findById(branchId);
        if (branch == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + branchId);
        }
        assertCurrentUserManagesBranch(branch);

        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found with ID: " + menuId));

        if (menu.getBranch() == null || !menu.getBranch().getId().equals(branchId)) {
            throw new ResourceNotFoundException("Menu with ID " + menuId + " does not belong to branch " + branchId);
        }

        if (Boolean.TRUE.equals(menu.getDeleted())) {
            throw new ResourceNotFoundException("Menu not found with ID: " + menuId);
        }

        menu.setDeleted(true);
        menu.setIsActive(false);
        if (menu.getSections() != null) {
            for (MenuSection section : menu.getSections()) {
                if (section.getItems() != null) {
                    for (MenuItem item : section.getItems()) {
                        item.setActive(false);
                        item.setAvailable(false);
                        menuRepository.updateItem(item);
                    }
                }
            }
        }
        menuRepository.update(menu);
    }

    @Override
    public MenuSectionDTO updateSection(UUID branchId, UUID menuId, UUID sectionId, UpdateMenuSectionRequestDTO request) {
        Branch branch = branchRepository.findById(branchId);
        if (branch == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + branchId);
        }
        assertCurrentUserManagesBranch(branch);

        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found with ID: " + menuId));

        if (menu.getBranch() == null || !menu.getBranch().getId().equals(branchId)) {
            throw new ResourceNotFoundException("Menu with ID " + menuId + " does not belong to branch " + branchId);
        }

        if (Boolean.TRUE.equals(menu.getDeleted())) {
            throw new ResourceNotFoundException("Menu not found with ID: " + menuId);
        }

        MenuSection section = menuRepository.findSectionById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu section not found with ID: " + sectionId));

        if (section.getMenu() == null || !section.getMenu().getId().equals(menuId)) {
            throw new ResourceNotFoundException("Section with ID " + sectionId + " does not belong to menu " + menuId);
        }

        section.setName(request.getName().trim());
        if (request.getOrderIndex() != null) {
            section.setOrderIndex(request.getOrderIndex());
        }

        MenuSection saved = menuRepository.updateSection(section);
        return mapToSectionDTO(saved);
    }

    @Override
    public void deleteSection(UUID branchId, UUID menuId, UUID sectionId) {
        Branch branch = branchRepository.findById(branchId);
        if (branch == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + branchId);
        }
        assertCurrentUserManagesBranch(branch);

        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found with ID: " + menuId));

        if (menu.getBranch() == null || !menu.getBranch().getId().equals(branchId)) {
            throw new ResourceNotFoundException("Menu with ID " + menuId + " does not belong to branch " + branchId);
        }

        if (Boolean.TRUE.equals(menu.getDeleted())) {
            throw new ResourceNotFoundException("Menu not found with ID: " + menuId);
        }

        MenuSection section = menuRepository.findSectionById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu section not found with ID: " + sectionId));

        if (section.getMenu() == null || !section.getMenu().getId().equals(menuId)) {
            throw new ResourceNotFoundException("Section with ID " + sectionId + " does not belong to menu " + menuId);
        }

        boolean hasReviews = false;
        if (section.getItems() != null) {
            for (MenuItem item : section.getItems()) {
                if ((item.getRatingsCount() != null && item.getRatingsCount() > 0)
                        || reviewRepository.existsByMenuItemId(item.getId())) {
                    hasReviews = true;
                    break;
                }
            }
        }

        if (hasReviews) {
            throw new ConflictException("Cannot delete section: it contains items with customer reviews.");
        }

        if (menu.getSections() != null) {
            menu.getSections().remove(section);
        }
        menuRepository.deleteSection(section);
    }

    @Override
    public MenuItemDTO addMenuItem(UUID branchId, UUID menuId, UUID sectionId, CreateMenuItemRequestDTO request) {
        Branch branch = branchRepository.findById(branchId);
        if (branch == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + branchId);
        }
        assertCurrentUserManagesBranch(branch);

        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found with ID: " + menuId));

        if (menu.getBranch() == null || !menu.getBranch().getId().equals(branchId)) {
            throw new ResourceNotFoundException("Menu with ID " + menuId + " does not belong to branch " + branchId);
        }

        if (Boolean.TRUE.equals(menu.getDeleted())) {
            throw new ResourceNotFoundException("Menu not found with ID: " + menuId);
        }

        MenuSection section = menuRepository.findSectionById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu section not found with ID: " + sectionId));

        if (section.getMenu() == null || !section.getMenu().getId().equals(menuId)) {
            throw new ResourceNotFoundException("Section with ID " + sectionId + " does not belong to menu " + menuId);
        }

        Product product = productRepository.findById(request.getProductId());
        if (product == null) {
            throw new ResourceNotFoundException("Product not found with ID: " + request.getProductId());
        }

        if (product.getBrand() == null || branch.getBrand() == null
                || !product.getBrand().getId().equals(branch.getBrand().getId())) {
            throw new AccessDeniedException("Access denied: Product does not belong to the same Brand as the Branch.");
        }

        Optional<MenuItem> existingItemOpt = menuRepository.findItemBySectionAndProduct(sectionId, product.getId());
        if (existingItemOpt.isPresent()) {
            MenuItem existing = existingItemOpt.get();
            if (Boolean.TRUE.equals(existing.getActive())) {
                throw new ConflictException("An active item with this product already exists in this section.");
            }
            existing.setActive(true);
            existing.setPrice(request.getPrice());
            existing.setAvailable(request.getIsAvailable() != null ? request.getIsAvailable() : true);
            existing.setOutOfStock(request.getIsOutOfStock() != null ? request.getIsOutOfStock() : false);
            MenuItem saved = menuRepository.updateItem(existing);
            return mapToMenuItemDTO(saved);
        }

        MenuItem newItem = MenuItem.builder()
                .menuSection(section)
                .product(product)
                .price(request.getPrice())
                .available(request.getIsAvailable() != null ? request.getIsAvailable() : true)
                .active(true)
                .outOfStock(request.getIsOutOfStock() != null ? request.getIsOutOfStock() : false)
                .averageRating(null)
                .ratingsCount(0L)
                .build();

        MenuItem saved = menuRepository.saveItem(newItem);
        if (section.getItems() != null) {
            section.getItems().add(saved);
        }
        return mapToMenuItemDTO(saved);
    }

    @Override
    public MenuItemDTO updateMenuItem(UUID branchId, UUID menuId, UUID sectionId, UUID itemId, UpdateMenuItemRequestDTO request) {
        Branch branch = branchRepository.findById(branchId);
        if (branch == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + branchId);
        }
        assertCurrentUserManagesBranch(branch);

        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found with ID: " + menuId));

        if (menu.getBranch() == null || !menu.getBranch().getId().equals(branchId)) {
            throw new ResourceNotFoundException("Menu with ID " + menuId + " does not belong to branch " + branchId);
        }

        if (Boolean.TRUE.equals(menu.getDeleted())) {
            throw new ResourceNotFoundException("Menu not found with ID: " + menuId);
        }

        MenuSection section = menuRepository.findSectionById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu section not found with ID: " + sectionId));

        if (section.getMenu() == null || !section.getMenu().getId().equals(menuId)) {
            throw new ResourceNotFoundException("Section with ID " + sectionId + " does not belong to menu " + menuId);
        }

        MenuItem item = menuRepository.findItemById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + itemId));

        if (item.getMenuSection() == null || !item.getMenuSection().getId().equals(sectionId)) {
            throw new ResourceNotFoundException("Menu item with ID " + itemId + " does not belong to section " + sectionId);
        }

        if (Boolean.FALSE.equals(item.getActive()) || (item.getMenuSection() != null
                && item.getMenuSection().getMenu() != null
                && Boolean.TRUE.equals(item.getMenuSection().getMenu().getDeleted()))) {
            throw new ResourceNotFoundException("Menu item not found with ID: " + itemId);
        }

        item.setPrice(request.getPrice());
        if (request.getIsAvailable() != null) {
            item.setAvailable(request.getIsAvailable());
        }
        if (request.getOutOfStock() != null) {
            item.setOutOfStock(request.getOutOfStock());
        }

        MenuItem saved = menuRepository.updateItem(item);
        return mapToMenuItemDTO(saved);
    }

    @Override
    public void deleteMenuItem(UUID branchId, UUID menuId, UUID sectionId, UUID itemId) {
        Branch branch = branchRepository.findById(branchId);
        if (branch == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + branchId);
        }
        assertCurrentUserManagesBranch(branch);

        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found with ID: " + menuId));

        if (menu.getBranch() == null || !menu.getBranch().getId().equals(branchId)) {
            throw new ResourceNotFoundException("Menu with ID " + menuId + " does not belong to branch " + branchId);
        }

        if (Boolean.TRUE.equals(menu.getDeleted())) {
            throw new ResourceNotFoundException("Menu not found with ID: " + menuId);
        }

        MenuSection section = menuRepository.findSectionById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu section not found with ID: " + sectionId));

        if (section.getMenu() == null || !section.getMenu().getId().equals(menuId)) {
            throw new ResourceNotFoundException("Section with ID " + sectionId + " does not belong to menu " + menuId);
        }

        MenuItem item = menuRepository.findItemById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + itemId));

        if (item.getMenuSection() == null || !item.getMenuSection().getId().equals(sectionId)) {
            throw new ResourceNotFoundException("Menu item with ID " + itemId + " does not belong to section " + sectionId);
        }

        if (Boolean.FALSE.equals(item.getActive()) || (item.getMenuSection() != null
                && item.getMenuSection().getMenu() != null
                && Boolean.TRUE.equals(item.getMenuSection().getMenu().getDeleted()))) {
            throw new ResourceNotFoundException("Menu item not found with ID: " + itemId);
        }

        item.setActive(false);
        item.setAvailable(false);
        menuRepository.updateItem(item);
    }

    @Override
    public MenuItemDTO updateStock(UUID branchId, UUID itemId, UpdateStockRequestDTO request) {
        Branch branch = branchRepository.findById(branchId);
        if (branch == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + branchId);
        }
        assertCurrentUserManagesBranch(branch);

        MenuItem item = menuRepository.findItemById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + itemId));

        Branch itemBranch = item.getBranch();
        if (itemBranch == null || !itemBranch.getId().equals(branchId)) {
            throw new ResourceNotFoundException("Menu item with ID " + itemId + " does not belong to branch " + branchId);
        }

        if (Boolean.FALSE.equals(item.getActive()) || (item.getMenuSection() != null
                && item.getMenuSection().getMenu() != null
                && Boolean.TRUE.equals(item.getMenuSection().getMenu().getDeleted()))) {
            throw new ResourceNotFoundException("Menu item not found with ID: " + itemId);
        }

        item.setOutOfStock(request.getOutOfStock());
        MenuItem saved = menuRepository.updateItem(item);
        return mapToMenuItemDTO(saved);
    }

    @Override
    public List<MenuDTO> getMenusByBranch(UUID branchId) {
        Branch branch = branchRepository.findById(branchId);
        if (branch == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + branchId);
        }

        List<Menu> allMenus = menuRepository.findByBranchId(branchId);
        if (isCurrentUserManagingBranch(branch)) {
            return allMenus.stream()
                    .filter(m -> !Boolean.TRUE.equals(m.getDeleted()))
                    .map(this::mapToMenuDTO)
                    .collect(Collectors.toList());
        }

        // Clientes y no autenticados solo ven menús con isActive = true y deleted = false
        return allMenus.stream()
                .filter(m -> Boolean.TRUE.equals(m.getIsActive()) && !Boolean.TRUE.equals(m.getDeleted()))
                .map(this::mapToMenuDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MenuDTO> getActiveMenusByBranch(UUID branchId) {
        Branch branch = branchRepository.findById(branchId);
        if (branch == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + branchId);
        }

        return menuRepository.findByBranchId(branchId).stream()
                .filter(m -> !Boolean.TRUE.equals(m.getDeleted()))
                .filter(Menu::isCurrentlyAvailable)
                .map(this::mapToMenuDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MenuDTO getCurrentlyActiveMenu(UUID branchId) {
        List<MenuDTO> activeMenus = getActiveMenusByBranch(branchId);
        if (activeMenus.isEmpty()) {
            throw new ResourceNotFoundException("No active menu currently available for branch ID: " + branchId);
        }
        return activeMenus.get(0);
    }

    @Override
    public MenuDTO getMenuById(UUID menuId) {
        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found with ID: " + menuId));
        if (Boolean.TRUE.equals(menu.getDeleted())) {
            throw new ResourceNotFoundException("Menu not found with ID: " + menuId);
        }
        return mapToMenuDTO(menu);
    }

    /**
     * Checks if the currently authenticated user is the owner or manager of the branch.
     */
    private boolean isCurrentUserManagingBranch(Branch branch) {
        String subject = com.tallerwebi.shared.SecurityUtils.getCurrentUserSub();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = (authentication != null && authentication.getPrincipal() instanceof Jwt jwt)
                ? jwt.getClaimAsString("email") : null;

        User owner = branch.getBrand() != null ? branch.getBrand().getOwner() : null;
        User manager = branch.getManager();

        return com.tallerwebi.shared.SecurityUtils.isSameUser(owner, null, subject, email)
                || com.tallerwebi.shared.SecurityUtils.isSameUser(manager, null, subject, email);
    }

    /**
     * Ownership check (anti-IDOR): the authenticated user must be the owner of the branch's brand
     * or the manager assigned to the branch. Users are matched by Cognito subject ("sub");
     * the verified "email" claim is only used as a fallback for users without a stored cognitoId.
     *
     * @throws AccessDeniedException if there is no JWT authentication or the user does not manage the branch
     */
    private void assertCurrentUserManagesBranch(Branch branch) {
        if (!isCurrentUserManagingBranch(branch)) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()
                    || !(authentication.getPrincipal() instanceof Jwt)) {
                throw new AccessDeniedException("Access denied: authentication is required.");
            }
            throw new AccessDeniedException("Access denied: you do not manage this branch.");
        }
    }

    private MenuDTO mapToMenuDTO(Menu menu) {
        List<MenuSectionDTO> sectionDTOs = new ArrayList<>();
        if (menu.getSections() != null) {
            sectionDTOs = menu.getSections().stream()
                    .sorted(Comparator.comparing(MenuSection::getOrderIndex, Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(MenuSection::getName, Comparator.nullsLast(Comparator.naturalOrder())))
                    .map(this::mapToSectionDTO)
                    .collect(Collectors.toList());
        }

        return MenuDTO.builder()
                .id(menu.getId())
                .branchId(menu.getBranch() != null ? menu.getBranch().getId() : null)
                .name(menu.getName())
                .isActive(menu.getIsActive())
                .deleted(menu.getDeleted())
                .startTime(menu.getStartTime())
                .endTime(menu.getEndTime())
                .isCurrentlyAvailable(menu.isCurrentlyAvailable())
                .sections(sectionDTOs)
                .build();
    }

    private MenuSectionDTO mapToSectionDTO(MenuSection section) {
        List<MenuItemDTO> itemDTOs = new ArrayList<>();
        if (section.getItems() != null) {
            itemDTOs = section.getItems().stream()
                    .filter(item -> Boolean.TRUE.equals(item.getActive()))
                    .map(this::mapToMenuItemDTO)
                    .collect(Collectors.toList());
        }

        return MenuSectionDTO.builder()
                .id(section.getId())
                .menuId(section.getMenu() != null ? section.getMenu().getId() : null)
                .name(section.getName())
                .orderIndex(section.getOrderIndex())
                .items(itemDTOs)
                .build();
    }

    private MenuItemDTO mapToMenuItemDTO(MenuItem item) {
        var product = item.getProduct();
        return MenuItemDTO.builder()
                .id(item.getId())
                .sectionId(item.getMenuSection() != null ? item.getMenuSection().getId() : null)
                .productId(product != null ? product.getId() : null)
                .name(product != null ? product.getName() : null)
                .description(product != null ? product.getDescription() : null)
                .imageUrl(product != null ? product.getImageUrl() : null)
                .category(product != null ? product.getCategory() : null)
                .type(product != null ? product.getType() : null)
                .price(item.getPrice())
                .available(item.getAvailable())
                .active(item.getActive())
                .outOfStock(item.getOutOfStock())
                .averageRating(item.getAverageRating())
                .ratingsCount(item.getRatingsCount())
                .build();
    }
}
