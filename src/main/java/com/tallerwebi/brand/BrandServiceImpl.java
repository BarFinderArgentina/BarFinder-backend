package com.tallerwebi.brand;

import com.tallerwebi.brand.dto.BrandRequestDTO;
import com.tallerwebi.brand.dto.BrandResponseDTO;
import com.tallerwebi.shared.SecurityUtils;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepository;
import com.tallerwebi.user.User;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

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

        if (!(user instanceof Owner owner)) {
            throw new RuntimeException("Access Denied: This action is exclusively for Bar Owner profiles.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(user);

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

        if (!(user instanceof Owner owner)) {
            throw new RuntimeException("Access Denied: This action is exclusively for Bar Owner profiles.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(user);

        Brand brand = brandRepository.findByOwner(owner);
        if (brand == null) {
            return null;
        }

        return mapToResponseDTO(brand);
    }

    private BrandResponseDTO mapToResponseDTO(Brand brand) {
        BrandResponseDTO dto = new BrandResponseDTO();
        dto.setId(brand.getId());
        dto.setName(brand.getName());
        if (brand.getOwner() != null) {
            dto.setOwnerEmail(brand.getOwner().getEmail());
        }
        return dto;
    }
}
