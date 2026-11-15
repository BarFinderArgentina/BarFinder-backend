package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.*;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.brand.BrandRepository;
import com.tallerwebi.product.Product;
import com.tallerwebi.product.ProductRepository;
import com.tallerwebi.shared.SecurityUtils;
import com.tallerwebi.user.Manager;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepository;
import com.tallerwebi.user.User;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service("branchService")
@Transactional
public class BranchServiceImpl implements BranchService {

    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final BrandRepository brandRepository;

    @Autowired
    public BranchServiceImpl(BranchRepository branchRepository,
                              UserRepository userRepository,
                              ProductRepository productRepository,
                              BrandRepository brandRepository) {
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.brandRepository = brandRepository;
    }

    @Override
    @CacheEvict(value = "sucursales", key = "#ownerEmail")
    public BranchResponseDTO createBranch(BranchRequestDTO request, String ownerEmail) {
        Owner owner = validateAndGetOwner(ownerEmail);
        Brand brand = brandRepository.findByOwner(owner);
        if (brand == null) {
            throw new RuntimeException("Brand not found for this owner.");
        }

        Branch newBranch = new Branch();
        newBranch.setName(request.getName());
        newBranch.setCapacity(request.getCapacity());
        newBranch.setAcceptsReservations(request.getAcceptsReservations());
        if (request.getVibeTags() != null) {
            newBranch.setVibeTags(new ArrayList<>(request.getVibeTags()));
        }

        BranchAddress address = new BranchAddress();
        address.setAddressText(request.getAddressText());
        address.setLocality(request.getLocality());
        address.setLatitude(request.getLatitude());
        address.setLongitude(request.getLongitude());

        newBranch.setBrand(brand);
        newBranch.setAddress(address);

        Branch saved = branchRepository.save(newBranch);
        return mapToResponseDTO(saved);
    }

    @Override
    @Cacheable(value = "sucursales", key = "#ownerEmail")
    public List<BranchResponseDTO> getBranches(String ownerEmail) {
        Owner owner = validateAndGetOwner(ownerEmail);
        Brand brand = brandRepository.findByOwner(owner);

        if (brand == null) {
            return new ArrayList<>();
        }

        List<Branch> branches = branchRepository.findByBrand(brand);
        List<BranchResponseDTO> dtos = new ArrayList<>();

        for (Branch b : branches) {
            dtos.add(mapToResponseDTO(b));
        }

        return dtos;
    }

    @Override
    @Cacheable(value = "menus", key = "#branchId")
    public List<MenuItemResponseDTO> getMenuForEditing(UUID branchId, String ownerEmail) {
        Owner owner = validateAndGetOwner(ownerEmail);
        Brand brand = brandRepository.findByOwner(owner);
        if (brand == null) {
            throw new RuntimeException("Brand not found.");
        }

        Branch branch = branchRepository.findById(branchId);
        if (branch == null || branch.getBrand() == null || !branch.getBrand().getId().equals(brand.getId())) {
            throw new RuntimeException("Branch not found or unauthorized.");
        }

        List<Product> catalog = productRepository.findByBrand(brand);
        List<MenuItemResponseDTO> result = new ArrayList<>();

        for (Product product : catalog) {
            MenuItemResponseDTO row = new MenuItemResponseDTO();
            row.setProductId(product.getId());
            row.setName(product.getName());
            row.setDescription(product.getDescription());
            row.setImageUrl(product.getImageUrl());
            row.setCategory(product.getCategory());
            row.setType(product.getType());

            result.add(row);
        }

        return result;
    }

    @Override
    @CacheEvict(value = "sucursales", key = "#ownerEmail")
    public BranchResponseDTO editBranch(UUID id, BranchRequestDTO request, String ownerEmail) {
        Branch original = branchRepository.findById(id);

        if (original == null) {
            throw new RuntimeException("Branch to edit does not exist.");
        }

        Owner brandOwner = original.getBrand() != null ? original.getBrand().getOwner() : null;
        String currentSub = SecurityUtils.getCurrentUserSub();
        if (!SecurityUtils.isSameUser(brandOwner, null, currentSub, ownerEmail)) {
            throw new RuntimeException("Access denied: You do not have permission to modify this branch.");
        }

        original.setName(request.getName());
        original.setCapacity(request.getCapacity());
        original.setAcceptsReservations(request.getAcceptsReservations());
        if (request.getVibeTags() != null) {
            original.setVibeTags(new ArrayList<>(request.getVibeTags()));
        }

        BranchAddress address = original.getAddress();
        if (address == null) {
            address = new BranchAddress();
            original.setAddress(address);
        }
        address.setAddressText(request.getAddressText());
        address.setLocality(request.getLocality());
        address.setLatitude(request.getLatitude());
        address.setLongitude(request.getLongitude());

        Branch updated = branchRepository.update(original);
        return mapToResponseDTO(updated);
    }

    @Override
    @CacheEvict(value = "menus", key = "#branchId")
    public void saveBranchMenu(UUID branchId, MenuEditRequestDTO request, String ownerEmail) {
        Owner owner = validateAndGetOwner(ownerEmail);
        Brand brand = brandRepository.findByOwner(owner);
        if (brand == null) {
            throw new RuntimeException("Brand not found.");
        }

        Branch branch = branchRepository.findById(branchId);
        if (branch == null || branch.getBrand() == null || !branch.getBrand().getId().equals(brand.getId())) {
            throw new RuntimeException("Unauthorized branch.");
        }
    }

    @Override
    public List<ItemSearchResultDTO> searchByProductOrderedByRating(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>();
        }
        List<MenuItem> list = branchRepository.searchByProductOrderedByRating(query.trim());
        List<ItemSearchResultDTO> results = new ArrayList<>();

        for (MenuItem mi : list) {
            String addressText = "";
            String locality = "";
            if (mi.getBranch() != null && mi.getBranch().getAddress() != null) {
                if (mi.getBranch().getAddress().getAddressText() != null) {
                    addressText = mi.getBranch().getAddress().getAddressText();
                }
                if (mi.getBranch().getAddress().getLocality() != null) {
                    locality = mi.getBranch().getAddress().getLocality();
                }
            }

            ItemSearchResultDTO dto = new ItemSearchResultDTO();
            dto.setBranchId(mi.getBranch() != null ? mi.getBranch().getId() : null);
            dto.setBranchName(mi.getBranch() != null ? mi.getBranch().getName() : "");
            dto.setProductName(mi.getProduct() != null ? mi.getProduct().getName() : "");
            dto.setPrice(mi.getPrice() != null ? mi.getPrice() : 0.0);
            results.add(dto);
        }

        return results;
    }

    @Override
    @CacheEvict(value = "menus", allEntries = true)
    public MenuItemResponseDTO updateOutOfStockStatus(UUID menuItemId, boolean outOfStock, String userEmail) {
        User user = userRepository.findByEmail(userEmail);
        if (user == null) {
            throw new RuntimeException("User not found.");
        }
        return new MenuItemResponseDTO();
    }

    @Override
    public ManagerValidationResponseDTO validateManagerRole(String userEmail) {
        User user = userRepository.findByEmail(userEmail);
        if (user instanceof Manager) {
            return new ManagerValidationResponseDTO(true, null, null);
        }
        return new ManagerValidationResponseDTO(false, null, null);
    }

    @Override
    public List<MenuItemResponseDTO> getActiveMenuForManager(String managerEmail) {
        return new ArrayList<>();
    }

    private Owner validateAndGetOwner(String ownerEmail) {
        User user = userRepository.findByEmail(ownerEmail);
        if (!(user instanceof Owner owner)) {
            throw new RuntimeException("Access Denied: Action is exclusively for Bar Owners.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(user);
        return owner;
    }

    private BranchResponseDTO mapToResponseDTO(Branch b) {
        BranchResponseDTO dto = new BranchResponseDTO();
        dto.setId(b.getId());
        dto.setName(b.getName());
        dto.setCapacity(b.getCapacity());
        if (b.getAcceptsReservations() != null) {
            dto.setAcceptsReservations(b.getAcceptsReservations());
        }
        if (b.getVibeTags() != null) {
            dto.setVibeTags(new ArrayList<>(b.getVibeTags()));
        }

        if (b.getAddress() != null) {
            dto.setAddressText(b.getAddress().getAddressText());
            dto.setLocality(b.getAddress().getLocality());
            dto.setLatitude(b.getAddress().getLatitude());
            dto.setLongitude(b.getAddress().getLongitude());
        }

        if (b.getManager() != null) {
            dto.setManagerEmail(b.getManager().getEmail());
        }

        return dto;
    }

    @Override
    public List<MenuItemResponseDTO> getBranchMenu(UUID branchId) {
        Branch branch = branchRepository.findById(branchId);
        if (branch == null) {
            throw new com.tallerwebi.shared.exception.ResourceNotFoundException("Branch not found with ID: " + branchId);
        }
        List<MenuItem> items = branchRepository.findMenuByBranch(branchId);
        return items.stream()
                .filter(mi -> mi.getActive() == null || Boolean.TRUE.equals(mi.getActive()))
                .map(this::mapMenuItemToResponseDTO)
                .toList();
    }

    private MenuItemResponseDTO mapMenuItemToResponseDTO(MenuItem mi) {
        MenuItemResponseDTO dto = new MenuItemResponseDTO();
        dto.setId(mi.getId());
        if (mi.getProduct() != null) {
            dto.setProductId(mi.getProduct().getId());
            dto.setName(mi.getProduct().getName());
            dto.setDescription(mi.getProduct().getDescription());
            dto.setImageUrl(mi.getProduct().getImageUrl());
            dto.setCategory(mi.getProduct().getCategory());
            dto.setType(mi.getProduct().getType());
        }
        dto.setPrice(mi.getPrice());
        dto.setActive(mi.getActive());
        dto.setAvailable(mi.getAvailable());
        dto.setOutOfStock(mi.getOutOfStock());
        dto.setAverageRating(mi.getAverageRating());
        dto.setRatingsCount(mi.getRatingsCount() != null ? mi.getRatingsCount() : 0L);
        return dto;
    }
}
