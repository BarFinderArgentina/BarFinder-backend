package com.tallerwebi.product;

import com.tallerwebi.branch.MenuItem;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.brand.BrandRepository;
import com.tallerwebi.product.dto.ProductRequestDTO;
import com.tallerwebi.product.dto.ProductResponseDTO;
import com.tallerwebi.search.SearchNormalizer;
import com.tallerwebi.shared.SecurityUtils;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepository;
import com.tallerwebi.user.User;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("productService")
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final BrandRepository brandRepository;
    private final UserRepository userRepository;

    @Autowired
    public ProductServiceImpl(ProductRepository productRepository, BrandRepository brandRepository, UserRepository userRepository) {
        this.productRepository = productRepository;
        this.brandRepository = brandRepository;
        this.userRepository = userRepository;
    }

    @Override
    public ProductResponseDTO createProduct(ProductRequestDTO request, String ownerEmail) {
        User user = userRepository.findByEmail(ownerEmail);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + ownerEmail);
        }
        if (!(user instanceof Owner owner)) {
            throw new AccessDeniedException("Access Denied: Only Bar Owners can create products.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(user);

        Brand brand = brandRepository.findByOwner(owner);
        if (brand == null) {
            throw new ResourceNotFoundException("Brand not found for this owner.");
        }

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .category(request.getCategory())
                .type(request.getType())
                .brand(brand)
                .build();

        productRepository.save(product);
        return mapToResponseDTO(product);
    }

    @Override
    public List<ProductResponseDTO> getProductsByOwner(String ownerEmail) {
        User user = userRepository.findByEmail(ownerEmail);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + ownerEmail);
        }
        if (!(user instanceof Owner owner)) {
            throw new AccessDeniedException("Access Denied: Only Bar Owners can view products.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(user);

        Brand brand = brandRepository.findByOwner(owner);
        if (brand == null) {
            return List.of();
        }

        return productRepository.findByBrand(brand).stream()
                .filter(p -> !Boolean.TRUE.equals(p.getDeleted()))
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ProductResponseDTO getProductById(UUID id, String ownerEmail) {
        Owner owner = validateAndGetOwner(ownerEmail, "view");
        Product product = getOwnedProductOrThrow(id, owner);
        return mapToResponseDTO(product);
    }

    @Override
    public ProductResponseDTO updateProduct(UUID id, ProductRequestDTO request, String ownerEmail) {
        Owner owner = validateAndGetOwner(ownerEmail, "update");
        Product product = getOwnedProductOrThrow(id, owner);

        product.setName(request.getName());
        // The Product @PreUpdate hook only fills a missing normalized name, so it is recomputed explicitly here.
        product.setNormalizedName(SearchNormalizer.normalize(request.getName()));
        product.setDescription(request.getDescription());
        product.setImageUrl(request.getImageUrl());
        product.setCategory(request.getCategory());
        product.setType(request.getType());

        Product updated = productRepository.update(product);
        return mapToResponseDTO(updated);
    }

    @Override
    public void deleteProduct(UUID id, String ownerEmail) {
        Owner owner = validateAndGetOwner(ownerEmail, "delete");
        Product product = getOwnedProductOrThrow(id, owner);

        product.setDeleted(true);
        productRepository.update(product);

        // Cascade: the product disappears right away from menus and /api/v1/search. Reviews are NOT touched.
        for (MenuItem item : productRepository.findMenuItemsByProduct(product)) {
            item.setActive(false);
            item.setAvailable(false);
        }
    }

    @Override
    public Product findById(UUID id) {
        return productRepository.findById(id);
    }

    private Owner validateAndGetOwner(String ownerEmail, String action) {
        User user = userRepository.findByEmail(ownerEmail);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + ownerEmail);
        }
        if (!(user instanceof Owner owner)) {
            throw new AccessDeniedException("Access Denied: Only Bar Owners can " + action + " products.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(user);
        return owner;
    }

    /**
     * Anti-IDOR: 404 when the product does not exist or was deleted, 403 when it belongs to another brand.
     */
    private Product getOwnedProductOrThrow(UUID id, Owner owner) {
        Product product = productRepository.findById(id);
        if (product == null || Boolean.TRUE.equals(product.getDeleted())) {
            throw new ResourceNotFoundException("Product not found with ID: " + id);
        }
        Brand ownerBrand = brandRepository.findByOwner(owner);
        if (ownerBrand == null || product.getBrand() == null
                || !product.getBrand().getId().equals(ownerBrand.getId())) {
            throw new AccessDeniedException("Access denied: Product does not belong to your brand.");
        }
        return product;
    }

    private ProductResponseDTO mapToResponseDTO(Product product) {
        ProductResponseDTO dto = new ProductResponseDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setImageUrl(product.getImageUrl());
        dto.setCategory(product.getCategory());
        dto.setType(product.getType());
        return dto;
    }
}
