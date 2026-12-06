package com.tallerwebi.reservation;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.branch.BranchRepository;
import com.tallerwebi.reservation.dto.ReservationRequestDTO;
import com.tallerwebi.reservation.dto.ReservationResponseDTO;
import com.tallerwebi.shared.Schedule;
import com.tallerwebi.shared.SecurityUtils;
import com.tallerwebi.shared.exception.ConflictException;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.shared.exception.UnauthenticatedException;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.User;
import com.tallerwebi.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("reservationService")
@Transactional
public class ReservationServiceImpl implements ReservationService {

    /**
     * How long a reservation occupies its seats. Two reservations overlap when their start times are
     * less than this many hours apart.
     */
    static final int RESERVATION_DURATION_HOURS = 2;

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final BranchRepository branchRepository;

    @Autowired
    public ReservationServiceImpl(
            ReservationRepository reservationRepository,
            UserRepository userRepository,
            BranchRepository branchRepository) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.branchRepository = branchRepository;
    }

    @Override
    public ReservationResponseDTO createReservation(ReservationRequestDTO request, String customerEmail) {
        User user = userRepository.findByEmail(customerEmail);
        if (!(user instanceof Customer customer)) {
            throw new AccessDeniedException("Access Denied: Only customers can create reservations.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(customer);

        // Pessimistic write lock on the branch row: concurrent reservation requests (and branch deletion)
        // for the same branch are serialized, so the capacity check below cannot be raced (no overbooking).
        Branch branch = branchRepository.findByIdForUpdate(request.getBranchId());
        if (branch == null || Boolean.TRUE.equals(branch.getDeleted())) {
            throw new ResourceNotFoundException("Branch not found with ID: " + request.getBranchId());
        }
        if (!Boolean.TRUE.equals(branch.getAcceptsReservations())) {
            throw new ConflictException("Branch does not accept reservations.");
        }
        assertBranchOpenAt(branch, request.getReservationDateTime());
        assertCapacityAvailable(branch, request.getReservationDateTime(), request.getPartySize());

        Reservation reservation = Reservation.builder()
                .customer(customer)
                .branch(branch)
                .partySize(request.getPartySize())
                .reservationDateTime(request.getReservationDateTime())
                .status(ReservationStatus.PENDING)
                .build();

        Reservation saved = reservationRepository.save(reservation);
        return mapToResponseDTO(saved);
    }

    @Override
    public List<ReservationResponseDTO> getCustomerReservations(String customerEmail) {
        User user = userRepository.findByEmail(customerEmail);
        if (!(user instanceof Customer customer)) {
            throw new AccessDeniedException("Access Denied: Only customers can view reservations.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(customer);

        return reservationRepository.findByCustomer(customer).stream()
                .filter(r -> r.getBranch() == null || !Boolean.TRUE.equals(r.getBranch().getDeleted()))
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ReservationResponseDTO> getBranchReservations(
            UUID branchId, LocalDate date, ReservationStatus status, String userEmail) {
        User user = resolveAuthenticatedUser(userEmail);

        Branch branch = branchRepository.findById(branchId);
        if (branch == null || Boolean.TRUE.equals(branch.getDeleted())) {
            throw new ResourceNotFoundException("Branch not found with ID: " + branchId);
        }
        if (!isBranchStaff(branch, user, userEmail)) {
            throw new AccessDeniedException("Access denied: you do not manage this branch.");
        }

        LocalDateTime from = date != null ? date.atStartOfDay() : null;
        LocalDateTime toExclusive = date != null ? date.plusDays(1).atStartOfDay() : null;

        return reservationRepository.findByBranch(branch, from, toExclusive, status).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ReservationResponseDTO getReservationById(UUID reservationId, String userEmail) {
        User user = resolveAuthenticatedUser(userEmail);

        Reservation reservation = reservationRepository.findById(reservationId);
        if (reservation == null) {
            throw new ResourceNotFoundException("Reservation not found with ID: " + reservationId);
        }
        assertCanAccessReservation(reservation, user, userEmail,
                "Access denied: You do not have permission to view this reservation.");
        assertBranchNotDeleted(reservation);

        return mapToResponseDTO(reservation);
    }

    @Override
    public Reservation findById(UUID id) {
        return reservationRepository.findById(id);
    }

    @Override
    public ReservationResponseDTO updateReservationStatus(
            UUID reservationId, ReservationStatus newStatus, String userEmail) {
        User user = resolveAuthenticatedUser(userEmail);

        Reservation reservation = reservationRepository.findById(reservationId);
        if (reservation == null) {
            throw new ResourceNotFoundException("Reservation not found with ID: " + reservationId);
        }

        // Anti-IDOR Ownership check: Only customer titular or branch staff can change reservation status
        assertCanAccessReservation(reservation, user, userEmail,
                "Access denied: You do not have permission to modify this reservation.");
        assertBranchNotDeleted(reservation);

        // Role transition restriction: Customers can only cancel their own reservations
        if (user instanceof Customer
                && (newStatus == ReservationStatus.CONFIRMED || newStatus == ReservationStatus.COMPLETED)) {
            throw new AccessDeniedException("Access denied: Customers can only cancel their reservations.");
        }

        Reservation updated = transitionStatus(reservation, newStatus);
        return mapToResponseDTO(updated);
    }

    @Override
    public Reservation transitionStatus(Reservation reservation, ReservationStatus newStatus) {
        if (reservation == null) {
            throw new ResourceNotFoundException("Reservation cannot be null");
        }
        ReservationStatus currentStatus = reservation.getStatus();
        if (currentStatus == newStatus) {
            return reservation;
        }

        // Validate lifecycle transitions
        boolean isValidTransition = switch (currentStatus) {
            case PENDING -> (newStatus == ReservationStatus.CONFIRMED || newStatus == ReservationStatus.CANCELLED);
            case CONFIRMED -> (newStatus == ReservationStatus.CANCELLED || newStatus == ReservationStatus.COMPLETED);
            case CANCELLED, COMPLETED -> false; // Terminal states
        };

        if (!isValidTransition) {
            throw new IllegalArgumentException(
                    String.format("Transición de estado inválida: no se puede pasar de %s a %s.", currentStatus, newStatus));
        }

        reservation.setStatus(newStatus);
        return reservationRepository.update(reservation);
    }

    /**
     * Validates that the requested reservation date/time falls within an open schedule slot of the branch.
     * Backward compatibility rule: if the branch has no schedules configured yet, the check is skipped.
     */
    private void assertBranchOpenAt(Branch branch, LocalDateTime requestedDateTime) {
        if (requestedDateTime == null) {
            return;
        }
        List<Schedule> schedules = branchRepository.findSchedulesByBranch(branch);
        if (schedules == null || schedules.isEmpty()) {
            return;
        }

        DayOfWeek requestedDay = requestedDateTime.getDayOfWeek();
        DayOfWeek previousDay = requestedDay.minus(1);
        LocalTime time = requestedDateTime.toLocalTime();

        boolean isOpen = schedules.stream().anyMatch(schedule -> isSlotOpenAt(schedule, requestedDay, previousDay, time));
        if (!isOpen) {
            throw new ConflictException("Branch is closed at the requested date and time.");
        }
    }

    private boolean isSlotOpenAt(Schedule schedule, DayOfWeek requestedDay, DayOfWeek previousDay, LocalTime time) {
        if (schedule == null || schedule.getDayOfWeek() == null
                || schedule.getOpenTime() == null || schedule.getCloseTime() == null) {
            return false;
        }
        LocalTime openTime = schedule.getOpenTime();
        LocalTime closeTime = schedule.getCloseTime();

        if (schedule.getDayOfWeek() == requestedDay) {
            if (openTime.isBefore(closeTime)) {
                return !time.isBefore(openTime) && time.isBefore(closeTime);
            }
            if (closeTime.isBefore(openTime)) {
                return !time.isBefore(openTime);
            }
        }

        if (schedule.getDayOfWeek() == previousDay && closeTime.isBefore(openTime)) {
            return time.isBefore(closeTime);
        }

        return false;
    }

    /**
     * Seats already taken by PENDING/CONFIRMED reservations overlapping the requested slot plus the requested
     * party must fit in the branch capacity. A branch without a configured capacity has no seat limit.
     */
    private void assertCapacityAvailable(Branch branch, LocalDateTime requestedDateTime, Integer requestedSeats) {
        Long capacity = branch.getCapacity();
        if (capacity == null || requestedDateTime == null || requestedSeats == null) {
            return;
        }
        LocalDateTime windowStart = requestedDateTime.minusHours(RESERVATION_DURATION_HOURS);
        LocalDateTime windowEnd = requestedDateTime.plusHours(RESERVATION_DURATION_HOURS);

        long occupiedSeats = reservationRepository.sumActivePartySizeInWindow(branch, windowStart, windowEnd);
        if (occupiedSeats + requestedSeats > capacity) {
            throw new ConflictException("Not enough capacity available for the requested date and time.");
        }
    }

    private User resolveAuthenticatedUser(String userEmail) {
        if (userEmail == null || userEmail.isBlank()) {
            throw new UnauthenticatedException("Authentication required to access reservations.");
        }
        User user = userRepository.findByEmail(userEmail);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + userEmail);
        }
        SecurityUtils.assertUserMatchesCurrentSub(user);
        return user;
    }

    private void assertCanAccessReservation(Reservation reservation, User user, String userEmail, String deniedMessage) {
        String currentSub = SecurityUtils.getCurrentUserSub();
        boolean isCustomerOwner = SecurityUtils.isSameUser(reservation.getCustomer(), user, currentSub, userEmail);
        if (!isCustomerOwner && !isBranchStaff(reservation.getBranch(), user, userEmail)) {
            throw new AccessDeniedException(deniedMessage);
        }
    }

    /**
     * True when the user is the owner of the branch's brand or the manager assigned to the branch.
     */
    private boolean isBranchStaff(Branch branch, User user, String userEmail) {
        if (branch == null) {
            return false;
        }
        String currentSub = SecurityUtils.getCurrentUserSub();
        boolean isBranchManager = SecurityUtils.isSameUser(branch.getManager(), user, currentSub, userEmail);
        boolean isBrandOwner = branch.getBrand() != null
                && SecurityUtils.isSameUser(branch.getBrand().getOwner(), user, currentSub, userEmail);
        return isBranchManager || isBrandOwner;
    }

    private void assertBranchNotDeleted(Reservation reservation) {
        if (reservation.getBranch() != null && Boolean.TRUE.equals(reservation.getBranch().getDeleted())) {
            throw new ResourceNotFoundException("Reservation not found with ID: " + reservation.getId());
        }
    }

    private ReservationResponseDTO mapToResponseDTO(Reservation r) {
        return ReservationResponseDTO.builder()
                .id(r.getId())
                .branchId(r.getBranch() != null ? r.getBranch().getId() : null)
                .branchName(r.getBranch() != null ? r.getBranch().getName() : null)
                .customerId(r.getCustomer() != null ? r.getCustomer().getId() : null)
                .customerName(r.getCustomer() != null ? r.getCustomer().getFullName() : null)
                .partySize(r.getPartySize())
                .reservationDateTime(r.getReservationDateTime())
                .status(r.getStatus())
                .build();
    }
}
