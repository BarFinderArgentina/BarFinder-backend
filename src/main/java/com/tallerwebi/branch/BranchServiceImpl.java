package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.AssignManagerRequestDTO;
import com.tallerwebi.branch.dto.BranchRequestDTO;
import com.tallerwebi.branch.dto.BranchResponseDTO;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.brand.BrandRepository;
import com.tallerwebi.shared.SecurityUtils;
import com.tallerwebi.shared.exception.ConflictException;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.user.Manager;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepository;
import com.tallerwebi.user.User;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service("branchService")
@Transactional
public class BranchServiceImpl implements BranchService {

    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final BrandRepository brandRepository;

    @Autowired
    public BranchServiceImpl(BranchRepository branchRepository,
                             UserRepository userRepository,
                             BrandRepository brandRepository) {
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.brandRepository = brandRepository;
    }

    @Override
    @CacheEvict(value = "sucursales", key = "#ownerEmail")
    public BranchResponseDTO createBranch(BranchRequestDTO request, String ownerEmail) {
        Owner owner = validateAndGetOwner(ownerEmail);
        Brand brand = brandRepository.findByOwner(owner);
        if (brand == null) {
            throw new ResourceNotFoundException("Brand not found for this owner.");
        }

        Branch newBranch = new Branch();
        newBranch.setName(request.getName());
        newBranch.setCapacity(request.getCapacity());
        newBranch.setAcceptsReservations(request.getAcceptsReservations());
        newBranch.setReservationToleranceMinutes(request.getReservationToleranceMinutes());
        newBranch.setQrToken(UUID.randomUUID().toString());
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
    @CacheEvict(value = "sucursales", key = "#ownerEmail")
    public BranchResponseDTO editBranch(UUID id, BranchRequestDTO request, String ownerEmail) {
        Branch original = branchRepository.findById(id);

        if (original == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + id);
        }

        Owner brandOwner = original.getBrand() != null ? original.getBrand().getOwner() : null;
        String currentSub = SecurityUtils.getCurrentUserSub();
        if (!SecurityUtils.isSameUser(brandOwner, null, currentSub, ownerEmail)) {
            throw new AccessDeniedException("Access denied: You do not have permission to modify this branch.");
        }

        original.setName(request.getName());
        original.setCapacity(request.getCapacity());
        original.setAcceptsReservations(request.getAcceptsReservations());
        original.setReservationToleranceMinutes(request.getReservationToleranceMinutes());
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
    @CacheEvict(value = "sucursales", key = "#ownerEmail")
    public BranchResponseDTO assignManager(UUID id, AssignManagerRequestDTO request, String ownerEmail) {
        validateAndGetOwner(ownerEmail);
        Branch branch = branchRepository.findById(id);

        if (branch == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + id);
        }

        Owner brandOwner = branch.getBrand() != null ? branch.getBrand().getOwner() : null;
        String currentSub = SecurityUtils.getCurrentUserSub();
        if (!SecurityUtils.isSameUser(brandOwner, null, currentSub, ownerEmail)) {
            throw new AccessDeniedException("Access denied: You do not have permission to modify this branch.");
        }

        User targetUser = userRepository.findByEmail(request.getManagerEmail());
        if (targetUser == null) {
            throw new ResourceNotFoundException("User not found with email: " + request.getManagerEmail());
        }
        if (!(targetUser instanceof Manager manager)) {
            throw new IllegalArgumentException("User with email " + request.getManagerEmail() + " is not a Manager.");
        }

        List<Branch> managedBranches = branchRepository.findByManager(manager);
        boolean assignedToOtherBrand = managedBranches.stream()
                .anyMatch(b -> b.getBrand() != null && !b.getBrand().getId().equals(branch.getBrand().getId()));
        if (assignedToOtherBrand) {
            throw new ConflictException("Manager is already assigned to a branch of a different brand.");
        }

        branch.setManager(manager);
        Branch updated = branchRepository.update(branch);
        return mapToResponseDTO(updated);
    }

    @Override
    @CacheEvict(value = "sucursales", key = "#ownerEmail")
    public void removeManager(UUID id, String ownerEmail) {
        validateAndGetOwner(ownerEmail);
        Branch branch = branchRepository.findById(id);

        if (branch == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + id);
        }

        Owner brandOwner = branch.getBrand() != null ? branch.getBrand().getOwner() : null;
        String currentSub = SecurityUtils.getCurrentUserSub();
        if (!SecurityUtils.isSameUser(brandOwner, null, currentSub, ownerEmail)) {
            throw new AccessDeniedException("Access denied: You do not have permission to modify this branch.");
        }

        branch.setManager(null);
        branchRepository.update(branch);
    }

    private Owner validateAndGetOwner(String ownerEmail) {
        User user = userRepository.findByEmail(ownerEmail);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + ownerEmail);
        }
        if (!(user instanceof Owner owner)) {
            throw new AccessDeniedException("Access Denied: Action is exclusively for Bar Owners.");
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
        dto.setReservationToleranceMinutes(b.getReservationToleranceMinutes());
        dto.setQrToken(b.getQrToken());
        if (b.getVibeTags() != null) {
            dto.setVibeTags(new ArrayList<>(b.getVibeTags()));
        }

        if (b.getAddress() != null) {
            dto.setAddressText(b.getAddress().getAddressText());
            dto.setLocality(b.getAddress().getLocality());
            dto.setLatitude(b.getAddress().getLatitude());
            dto.setLongitude(b.getAddress().getLongitude());
        }

        if (b.getBrand() != null) {
            dto.setBrandId(b.getBrand().getId());
            dto.setBrandName(b.getBrand().getName());
        }

        if (b.getManager() != null) {
            dto.setManagerEmail(b.getManager().getEmail());
        }

        return dto;
    }
}
