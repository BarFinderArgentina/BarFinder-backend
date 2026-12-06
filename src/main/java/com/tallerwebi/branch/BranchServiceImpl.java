package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.AssignManagerRequestDTO;
import com.tallerwebi.branch.dto.BranchRequestDTO;
import com.tallerwebi.branch.dto.BranchResponseDTO;
import com.tallerwebi.branch.dto.PublicBranchResponseDTO;
import com.tallerwebi.branch.dto.ScheduleItemRequestDTO;
import com.tallerwebi.branch.dto.ScheduleResponseDTO;
import com.tallerwebi.branch.dto.UpdateBranchSchedulesRequestDTO;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.brand.BrandRepository;
import com.tallerwebi.reservation.ReservationRepository;
import com.tallerwebi.shared.Schedule;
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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("branchService")
@Transactional
public class BranchServiceImpl implements BranchService {

    private static final int SECONDS_PER_DAY = 86_400;
    private static final int DAYS_PER_WEEK = 7;

    private record TimeInterval(int startSecondOfWeek, int endSecondOfWeek) {}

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
        if (request.getEstablishmentType() != null) {
            newBranch.setEstablishmentType(request.getEstablishmentType());
        }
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
        if (request.getEstablishmentType() != null) {
            original.setEstablishmentType(request.getEstablishmentType());
        }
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

    @Override
    public List<ScheduleResponseDTO> getSchedules(UUID branchId) {
        Branch branch = getActiveBranchOrThrow(branchId);
        return branchRepository.findSchedulesByBranch(branch).stream()
                .sorted(Comparator.comparing(Schedule::getDayOfWeek)
                        .thenComparing(Schedule::getOpenTime))
                .map(this::mapToScheduleDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ScheduleResponseDTO> updateSchedules(UUID branchId, UpdateBranchSchedulesRequestDTO request) {
        Branch branch = getActiveBranchOrThrow(branchId);
        assertCurrentUserManagesBranch(branch);

        if (request == null || request.getSchedules() == null) {
            throw new IllegalArgumentException("schedules list is required.");
        }

        validateSchedules(request.getSchedules());

        branchRepository.deleteSchedulesByBranch(branch);

        List<Schedule> savedSchedules = new ArrayList<>();
        for (ScheduleItemRequestDTO slot : request.getSchedules()) {
            Schedule schedule = Schedule.builder()
                    .branch(branch)
                    .dayOfWeek(slot.getDayOfWeek())
                    .openTime(slot.getOpenTime())
                    .closeTime(slot.getCloseTime())
                    .build();
            savedSchedules.add(branchRepository.saveSchedule(schedule));
        }

        return savedSchedules.stream()
                .sorted(Comparator.comparing(Schedule::getDayOfWeek)
                        .thenComparing(Schedule::getOpenTime))
                .map(this::mapToScheduleDTO)
                .collect(Collectors.toList());
    }

    private void validateSchedules(List<ScheduleItemRequestDTO> slots) {
        List<TimeInterval> intervals = new ArrayList<>();

        for (ScheduleItemRequestDTO slot : slots) {
            if (slot == null || slot.getDayOfWeek() == null
                    || slot.getOpenTime() == null || slot.getCloseTime() == null) {
                throw new IllegalArgumentException("Each schedule slot must specify dayOfWeek, openTime, and closeTime.");
            }
            if (slot.getOpenTime().equals(slot.getCloseTime())) {
                throw new IllegalArgumentException("openTime and closeTime cannot be equal (zero-duration schedule slot is not allowed).");
            }

            int dayIndex = slot.getDayOfWeek().getValue() - 1;
            int dayOffset = dayIndex * SECONDS_PER_DAY;
            int openSec = slot.getOpenTime().toSecondOfDay();
            int closeSec = slot.getCloseTime().toSecondOfDay();

            if (openSec < closeSec) {
                intervals.add(new TimeInterval(dayOffset + openSec, dayOffset + closeSec));
            } else {
                intervals.add(new TimeInterval(dayOffset + openSec, dayOffset + SECONDS_PER_DAY));
                if (closeSec > 0) {
                    int nextDayIndex = (dayIndex + 1) % DAYS_PER_WEEK;
                    int nextDayOffset = nextDayIndex * SECONDS_PER_DAY;
                    intervals.add(new TimeInterval(nextDayOffset, nextDayOffset + closeSec));
                }
            }
        }

        intervals.sort(Comparator.comparingInt(TimeInterval::startSecondOfWeek)
                .thenComparingInt(TimeInterval::endSecondOfWeek));

        for (int i = 0; i < intervals.size() - 1; i++) {
            TimeInterval current = intervals.get(i);
            TimeInterval next = intervals.get(i + 1);
            if (current.endSecondOfWeek() > next.startSecondOfWeek()) {
                throw new IllegalArgumentException("Schedule slots cannot overlap (including overnight spillover across midnight).");
            }
        }
    }

    private boolean isCurrentUserManagingBranch(Branch branch) {
        String subject = SecurityUtils.getCurrentUserSub();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = (authentication != null && authentication.getPrincipal() instanceof Jwt jwt)
                ? jwt.getClaimAsString("email") : null;

        User owner = branch.getBrand() != null ? branch.getBrand().getOwner() : null;
        User manager = branch.getManager();

        return SecurityUtils.isSameUser(owner, null, subject, email)
                || SecurityUtils.isSameUser(manager, null, subject, email);
    }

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

    private ScheduleResponseDTO mapToScheduleDTO(Schedule schedule) {
        return ScheduleResponseDTO.builder()
                .id(schedule.getId())
                .branchId(schedule.getBranch() != null ? schedule.getBranch().getId() : null)
                .dayOfWeek(schedule.getDayOfWeek())
                .openTime(schedule.getOpenTime())
                .closeTime(schedule.getCloseTime())
                .build();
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
        dto.setEstablishmentType(b.getEstablishmentType());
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
