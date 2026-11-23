package com.tallerwebi.product;

import com.tallerwebi.brand.Brand;
import com.tallerwebi.brand.BrandRepository;
import com.tallerwebi.product.dto.ProductRequestDTO;
import com.tallerwebi.product.dto.ProductResponseDTO;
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
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Product findById(UUID id) {
        return productRepository.findById(id);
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
