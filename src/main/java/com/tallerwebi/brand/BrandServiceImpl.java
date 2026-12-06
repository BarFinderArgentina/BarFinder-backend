package com.tallerwebi.brand;

import com.tallerwebi.brand.dto.BrandRequestDTO;
import com.tallerwebi.brand.dto.BrandResponseDTO;
import com.tallerwebi.brand.dto.PublicBrandResponseDTO;
import com.tallerwebi.brand.dto.UpdateBrandRequestDTO;
import com.tallerwebi.shared.SecurityUtils;
import com.tallerwebi.shared.exception.BrandAlreadyExistsException;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepository;
import com.tallerwebi.user.User;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service("brandService")
@Transactional
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;
    private final UserRepository userRepository;

    @Autowired
    public BrandServiceImpl(BrandRepository brandRepository, UserRepository userRepository) {
        this.brandRepository = brandRepository;
        this.userRepository = userRepository;
    }

    @Override
    @CacheEvict(value = "locales", key = "#ownerEmail")
    public BrandResponseDTO linkBrandToOwner(BrandRequestDTO request, String ownerEmail) {
        User user = userRepository.findByEmail(ownerEmail);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + ownerEmail);
        }

        if (!(user instanceof Owner owner)) {
            throw new AccessDeniedException("Access Denied: This action is exclusively for Bar Owner profiles.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(user);

        Brand existingBrand = brandRepository.findByOwner(owner);
        if (existingBrand != null) {
            throw new BrandAlreadyExistsException("El dueño ya posee una marca registrada.");
        }

        Brand newBrand = new Brand();
        newBrand.setName(request.getName());
        newBrand.setOwner(owner);

        brandRepository.save(newBrand);

        return mapToResponseDTO(newBrand);
    }

    @Override
    @Cacheable(value = "locales", key = "#ownerEmail")
    public BrandResponseDTO getBrandByOwner(String ownerEmail) {
        User user = userRepository.findByEmail(ownerEmail);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + ownerEmail);
        }

        if (!(user instanceof Owner owner)) {
            throw new AccessDeniedException("Access Denied: This action is exclusively for Bar Owner profiles.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(user);

        Brand brand = brandRepository.findByOwner(owner);
        if (brand == null) {
            return null;
        }

        return mapToResponseDTO(brand);
    }

    @Override
    @CacheEvict(value = "locales", key = "#ownerEmail")
    public BrandResponseDTO updateMyBrand(UpdateBrandRequestDTO request, String ownerEmail) {
        User user = userRepository.findByEmail(ownerEmail);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + ownerEmail);
        }

        if (!(user instanceof Owner owner)) {
            throw new AccessDeniedException("Access Denied: This action is exclusively for Bar Owner profiles.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(user);

        Brand brand = brandRepository.findByOwner(owner);
        if (brand == null) {
            throw new ResourceNotFoundException("Brand not found for this owner.");
        }

        // Explicit field-by-field copy from the DTO (no Mass Assignment of id / owner).
        brand.setName(request.getName().trim());
        brand.setLogoUrl(request.getLogoUrl());
        brand.setDescription(request.getDescription());

        Brand updated = brandRepository.update(brand);
        return mapToResponseDTO(updated);
    }

    @Override
    public PublicBrandResponseDTO getPublicBrandById(UUID id) {
        Brand brand = brandRepository.findById(id);
        if (brand == null) {
            throw new ResourceNotFoundException("Brand not found with ID: " + id);
        }
        return PublicBrandResponseDTO.builder()
                .id(brand.getId())
                .name(brand.getName())
                .logoUrl(brand.getLogoUrl())
                .description(brand.getDescription())
                .build();
    }

    private BrandResponseDTO mapToResponseDTO(Brand brand) {
        BrandResponseDTO dto = new BrandResponseDTO();
        dto.setId(brand.getId());
        dto.setName(brand.getName());
        dto.setLogoUrl(brand.getLogoUrl());
        dto.setDescription(brand.getDescription());
        if (brand.getOwner() != null) {
            dto.setOwnerEmail(brand.getOwner().getEmail());
        }
        return dto;
    }
}
