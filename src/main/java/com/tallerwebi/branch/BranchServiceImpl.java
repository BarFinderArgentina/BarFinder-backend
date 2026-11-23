package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.AssignManagerRequestDTO;
import com.tallerwebi.branch.dto.BranchRequestDTO;
import com.tallerwebi.branch.dto.BranchResponseDTO;
import com.tallerwebi.branch.dto.PublicBranchResponseDTO;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.brand.BrandRepository;
import com.tallerwebi.reservation.ReservationRepository;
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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service("branchService")
@Transactional
public class BranchServiceImpl implements BranchService {

    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final BrandRepository brandRepository;
    private final ReservationRepository reservationRepository;
    private final MenuRepository menuRepository;

    @Autowired
    public BranchServiceImpl(BranchRepository branchRepository,
                             UserRepository userRepository,
                             BrandRepository brandRepository,
                             ReservationRepository reservationRepository,
                             MenuRepository menuRepository) {
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.brandRepository = brandRepository;
        this.reservationRepository = reservationRepository;
        this.menuRepository = menuRepository;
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
            if (!Boolean.TRUE.equals(b.getDeleted())) {
                dtos.add(mapToResponseDTO(b));
            }
        }

        return dtos;
    }

    @Override
    public PublicBranchResponseDTO getPublicBranchById(UUID id) {
        Branch branch = getActiveBranchOrThrow(id);
        return mapToPublicDTO(branch);
    }

    @Override
    @CacheEvict(value = "sucursales", key = "#ownerEmail")
    public BranchResponseDTO editBranch(UUID id, BranchRequestDTO request, String ownerEmail) {
        Branch original = getActiveBranchOrThrow(id);

        assertCurrentUserOwnsBranch(original, ownerEmail);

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
    public void deleteBranch(UUID id, String ownerEmail) {
        validateAndGetOwner(ownerEmail);

        // Locks the branch row: a reservation being created concurrently either commits first (and blocks this
        // deletion with 409) or waits and then finds the branch already deleted (404).
        Branch branch = branchRepository.findByIdForUpdate(id);
        if (branch == null || Boolean.TRUE.equals(branch.getDeleted())) {
            throw new ResourceNotFoundException("Branch not found with ID: " + id);
        }

        assertCurrentUserOwnsBranch(branch, ownerEmail);

        if (reservationRepository.countFutureActiveByBranch(branch, LocalDateTime.now()) > 0) {
            throw new ConflictException("Cannot delete branch: it has future pending or confirmed reservations.");
        }

        branch.setDeleted(true);
        branch.setManager(null);
        branchRepository.update(branch);

        // Logical cascade over menus and items; visits, reviews and reservations are preserved.
        for (Menu menu : menuRepository.findByBranchId(branch.getId())) {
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
    }

    @Override
    @CacheEvict(value = "sucursales", key = "#ownerEmail")
    public BranchResponseDTO assignManager(UUID id, AssignManagerRequestDTO request, String ownerEmail) {
        validateAndGetOwner(ownerEmail);
        Branch branch = getActiveBranchOrThrow(id);

        assertCurrentUserOwnsBranch(branch, ownerEmail);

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
        Branch branch = getActiveBranchOrThrow(id);

        assertCurrentUserOwnsBranch(branch, ownerEmail);

        branch.setManager(null);
        branchRepository.update(branch);
    }

    /**
     * Resolves a branch that exists and has not been logically deleted; otherwise answers 404.
     */
    private Branch getActiveBranchOrThrow(UUID id) {
        Branch branch = branchRepository.findById(id);
        if (branch == null || Boolean.TRUE.equals(branch.getDeleted())) {
            throw new ResourceNotFoundException("Branch not found with ID: " + id);
        }
        return branch;
    }

    /**
     * Anti-IDOR: only the owner of the branch's brand can modify it.
     */
    private void assertCurrentUserOwnsBranch(Branch branch, String ownerEmail) {
        Owner brandOwner = branch.getBrand() != null ? branch.getBrand().getOwner() : null;
        String currentSub = SecurityUtils.getCurrentUserSub();
        if (!SecurityUtils.isSameUser(brandOwner, null, currentSub, ownerEmail)) {
            throw new AccessDeniedException("Access denied: You do not have permission to modify this branch.");
        }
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

    /**
     * Anti-PII mapping: intentionally never copies qrToken nor the manager (email).
     */
    private PublicBranchResponseDTO mapToPublicDTO(Branch b) {
        PublicBranchResponseDTO.PublicBranchResponseDTOBuilder builder = PublicBranchResponseDTO.builder()
                .id(b.getId())
                .name(b.getName())
                .establishmentType(b.getEstablishmentType())
                .capacity(b.getCapacity())
                .acceptsReservations(b.getAcceptsReservations())
                .reservationToleranceMinutes(b.getReservationToleranceMinutes())
                .vibeTags(b.getVibeTags() != null ? new ArrayList<>(b.getVibeTags()) : new ArrayList<>());

        if (b.getAddress() != null) {
            builder.addressText(b.getAddress().getAddressText())
                    .locality(b.getAddress().getLocality())
                    .latitude(b.getAddress().getLatitude())
                    .longitude(b.getAddress().getLongitude());
        }
        if (b.getBrand() != null) {
            builder.brandId(b.getBrand().getId()).brandName(b.getBrand().getName());
        }
        return builder.build();
    }
}
