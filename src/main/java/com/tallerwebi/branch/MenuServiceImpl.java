package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.*;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.user.User;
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
import java.util.UUID;
import java.util.stream.Collectors;

@Service("menuService")
@Transactional
public class MenuServiceImpl implements MenuService {

    private final MenuRepository menuRepository;
    private final BranchRepository branchRepository;

    @Autowired
    public MenuServiceImpl(MenuRepository menuRepository, BranchRepository branchRepository) {
        this.menuRepository = menuRepository;
        this.branchRepository = branchRepository;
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
            throw new IllegalArgumentException("Menu with ID " + menuId + " does not belong to branch " + branchId);
        }

        MenuSection section = MenuSection.builder()
                .name(request.getName().trim())
                .orderIndex(request.getOrderIndex() != null ? request.getOrderIndex() : 0)
                .menu(menu)
                .build();

        MenuSection saved = menuRepository.saveSection(section);
        return mapToSectionDTO(saved);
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
                    .map(this::mapToMenuDTO)
                    .collect(Collectors.toList());
        }

        // Clientes y no autenticados solo ven menús con isActive = true
        return allMenus.stream()
                .filter(m -> Boolean.TRUE.equals(m.getIsActive()))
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
