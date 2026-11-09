package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.*;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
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

        return menuRepository.findByBranchId(branchId).stream()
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
