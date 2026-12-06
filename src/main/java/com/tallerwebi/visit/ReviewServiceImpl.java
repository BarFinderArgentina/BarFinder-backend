package com.tallerwebi.visit;

import com.tallerwebi.branch.BranchRepository;
import com.tallerwebi.branch.MenuItem;
import com.tallerwebi.shared.exception.BranchMismatchException;
import com.tallerwebi.shared.exception.ConflictException;
import com.tallerwebi.shared.exception.DuplicateReviewException;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.shared.exception.UnauthorizedVisitException;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.User;
import com.tallerwebi.user.UserRepository;
import com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO;
import com.tallerwebi.visit.dto.CreateReviewRequestDTO;
import com.tallerwebi.visit.dto.MenuItemRatingAggregate;
import com.tallerwebi.visit.dto.MenuItemRatingStatsDTO;
import com.tallerwebi.visit.dto.ReviewBatchResponseDTO;
import com.tallerwebi.visit.dto.ReviewResponseDTO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service("reviewService")
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final VisitRepository visitRepository;
    private final UserRepository userRepository;
    private final BranchRepository branchRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${barfinder.ratings.minimum-confidence-votes:15}")
    private double minimumConfidenceVotes = 15.0;

    @Autowired
    public ReviewServiceImpl(
            ReviewRepository reviewRepository,
            VisitRepository visitRepository,
            UserRepository userRepository,
            BranchRepository branchRepository) {
        this.reviewRepository = reviewRepository;
        this.visitRepository = visitRepository;
        this.userRepository = userRepository;
        this.branchRepository = branchRepository;
    }

    // Setter for testing / custom configurations
    public void setMinimumConfidenceVotes(double minimumConfidenceVotes) {
        this.minimumConfidenceVotes = minimumConfidenceVotes;
    }

    public void setEntityManager(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    private Customer validateCustomer(String customerEmail) {
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new com.tallerwebi.shared.exception.UnauthenticatedException("Authentication required to create a review.");
        }
        User user = userRepository.findByEmail(customerEmail);
        if (user == null) {
            throw new ResourceNotFoundException("Customer not found with email: " + customerEmail);
        }
        if (!(user instanceof Customer customer)) {
            throw new UnauthorizedVisitException("Only customers can create reviews.");
        }
        com.tallerwebi.shared.SecurityUtils.assertUserMatchesCurrentSub(customer);
        return customer;
    }

    private Visit validateVisitForReview(UUID visitId, Customer customer) {
        if (visitId == null) {
            throw new IllegalArgumentException("visitId is mandatory.");
        }
        Visit visit = visitRepository.findById(visitId);
        if (visit == null) {
            throw new ResourceNotFoundException("Visit not found with ID: " + visitId);
        }

        if (visit.getCustomer() == null || !com.tallerwebi.shared.SecurityUtils.isSameUser(
                visit.getCustomer(), customer, com.tallerwebi.shared.SecurityUtils.getCurrentUserSub(), customer.getEmail())) {
            throw new UnauthorizedVisitException("The visit does not belong to the authenticated customer.");
        }

        // Paso 1: Estados de Visit que permiten Review (ACTIVE o COMPLETED)
        if (visit.getStatus() != VisitStatus.ACTIVE && visit.getStatus() != VisitStatus.COMPLETED) {
            throw new ConflictException("Solo se pueden calificar visitas activas o completadas. Estado actual: " + visit.getStatus());
        }

        return visit;
    }

    private MenuItem validateMenuItemForVisit(UUID menuItemId, Visit visit) {
        if (menuItemId == null) {
            throw new IllegalArgumentException("menuItemId is mandatory.");
        }
        MenuItem menuItem = branchRepository.findMenuItemById(menuItemId);
        if (menuItem == null) {
            throw new ResourceNotFoundException("MenuItem not found with ID: " + menuItemId);
        }

        if (visit.getBranch() == null || menuItem.getBranch() == null
                || !visit.getBranch().getId().equals(menuItem.getBranch().getId())) {
            throw new BranchMismatchException("MenuItem does not belong to the Branch where the Visit took place.");
        }

        if (reviewRepository.existsByVisitIdAndMenuItemId(visit.getId(), menuItem.getId())) {
            throw new DuplicateReviewException("A review already exists for this MenuItem in this Visit.");
        }

        return menuItem;
    }

    @Override
    public ReviewResponseDTO createReview(CreateReviewRequestDTO request, String customerEmail) {
        if (request == null || request.getRating() == null || request.getRating() < 1 || request.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }

        Customer customer = validateCustomer(customerEmail);
        Visit visit = validateVisitForReview(request.getVisitId(), customer);
        MenuItem menuItem = validateMenuItemForVisit(request.getMenuItemId(), visit);

        // Paso 9: Lock pesimista sobre el MenuItem para proteger concurrencia
        branchRepository.findMenuItemByIdWithLock(menuItem.getId());

        Review review = Review.builder()
                .visit(visit)
                .menuItem(menuItem)
                .rating(request.getRating())
                .comment(request.getComment())
                .photoUrl(request.getPhotoUrl())
                .createdAt(LocalDateTime.now())
                .build();

        Review saved = reviewRepository.save(review);
        if (entityManager != null) {
            entityManager.flush();
        }

        // Paso 7: Recalcular estadÃ­sticas del MenuItem afectado dentro de la misma transacciÃ³n
        recalculateMenuItemRating(menuItem.getId());

        return mapToResponseDTO(saved);
    }

    @Override
    public ReviewBatchResponseDTO createReviewsBatch(CreateReviewBatchRequestDTO request, String customerEmail) {
        if (request == null || request.getReviews() == null || request.getReviews().isEmpty()) {
            throw new IllegalArgumentException("El lote de reviews no puede estar vacÃ­o.");
        }

        Customer customer = validateCustomer(customerEmail);
        Visit visit = validateVisitForReview(request.getVisitId(), customer);

        // Paso 9: Detectar duplicados dentro del mismo payload
        Set<UUID> seenItemIds = new HashSet<>();
        for (var r : request.getReviews()) {
            if (r.getMenuItemId() == null) {
                throw new IllegalArgumentException("menuItemId is mandatory for each review.");
            }
            if (r.getRating() == null || r.getRating() < 1 || r.getRating() > 5) {
                throw new IllegalArgumentException("Rating must be between 1 and 5.");
            }
            if (!seenItemIds.add(r.getMenuItemId())) {
                throw new IllegalArgumentException("El lote contiene productos duplicados (menuItemId: " + r.getMenuItemId() + ").");
            }
        }

        // Paso 9: Bloquear MenuItems en orden determinista por UUID para prevenir deadlocks
        List<UUID> sortedItemIds = request.getReviews().stream()
                .map(com.tallerwebi.visit.dto.CreateMenuItemReviewDTO::getMenuItemId)
                .distinct()
                .sorted()
                .toList();

        for (UUID itemId : sortedItemIds) {
            branchRepository.findMenuItemByIdWithLock(itemId);
        }

        // Paso 11: Validar todos los MenuItems antes de persistir ninguno (Atomicidad total)
        List<Review> reviewsToSave = new ArrayList<>();
        for (var itemDto : request.getReviews()) {
            MenuItem menuItem = validateMenuItemForVisit(itemDto.getMenuItemId(), visit);
            Review review = Review.builder()
                    .visit(visit)
                    .menuItem(menuItem)
                    .rating(itemDto.getRating())
                    .comment(itemDto.getComment())
                    .photoUrl(itemDto.getPhotoUrl())
                    .createdAt(LocalDateTime.now())
                    .build();
            reviewsToSave.add(review);
        }

        // Persistir todas las reviews en la misma transacciÃ³n
        List<ReviewResponseDTO> savedResponses = new ArrayList<>();
        for (Review r : reviewsToSave) {
            Review saved = reviewRepository.save(r);
            savedResponses.add(mapToResponseDTO(saved));
        }

        if (entityManager != null) {
            entityManager.flush();
        }

        // Paso 8: Recalcular estadÃ­sticas Ãºnicamente de los MenuItems afectados
        for (UUID itemId : sortedItemIds) {
            recalculateMenuItemRating(itemId);
        }

        return ReviewBatchResponseDTO.builder()
                .visitId(visit.getId())
                .createdCount(savedResponses.size())
                .reviews(savedResponses)
                .build();
    }

    @Override
    public MenuItemRatingStatsDTO recalculateMenuItemRating(UUID menuItemId) {
        if (menuItemId == null) {
            throw new IllegalArgumentException("menuItemId is mandatory.");
        }
        MenuItem menuItem = branchRepository.findMenuItemByIdWithLock(menuItemId);
        if (menuItem == null) {
            throw new ResourceNotFoundException("MenuItem not found with ID: " + menuItemId);
        }

        MenuItemRatingAggregate aggregate = reviewRepository.getRatingAggregateByMenuItem(menuItemId);
        if (aggregate == null || aggregate.ratingsCount() == null || aggregate.ratingsCount() == 0L) {
            menuItem.setAverageRating(null);
            menuItem.setRatingsCount(0L);
        } else {
            menuItem.setAverageRating(aggregate.averageRating());
            menuItem.setRatingsCount(aggregate.ratingsCount());
        }
        branchRepository.updateMenuItem(menuItem);
        if (entityManager != null) {
            entityManager.flush();
        }

        Double globalAvg = reviewRepository.getGlobalAverageRating();
        Double confidenceScore = ConfidenceScoreCalculator.calculate(
                menuItem.getAverageRating(),
                menuItem.getRatingsCount(),
                globalAvg,
                minimumConfidenceVotes
        );

        return MenuItemRatingStatsDTO.builder()
                .menuItemId(menuItemId)
                .averageRating(menuItem.getAverageRating())
                .ratingsCount(menuItem.getRatingsCount())
                .confidenceScore(confidenceScore)
                .build();
    }

    @Override
    public MenuItemRatingStatsDTO getMenuItemRatingStats(UUID menuItemId) {
        if (menuItemId == null) {
            throw new IllegalArgumentException("menuItemId is mandatory.");
        }
        MenuItem menuItem = branchRepository.findMenuItemById(menuItemId);
        if (menuItem == null) {
            throw new ResourceNotFoundException("MenuItem not found with ID: " + menuItemId);
        }

        Double globalAvg = reviewRepository.getGlobalAverageRating();
        Double confidenceScore = ConfidenceScoreCalculator.calculate(
                menuItem.getAverageRating(),
                menuItem.getRatingsCount(),
                globalAvg,
                minimumConfidenceVotes
        );

        return MenuItemRatingStatsDTO.builder()
                .menuItemId(menuItemId)
                .averageRating(menuItem.getAverageRating())
                .ratingsCount(menuItem.getRatingsCount() != null ? menuItem.getRatingsCount() : 0L)
                .confidenceScore(confidenceScore)
                .build();
    }

    @Override
    public List<ReviewResponseDTO> getVisitReviews(UUID visitId, String customerEmail) {
        Customer customer = validateCustomer(customerEmail);
        if (visitId == null) {
            throw new IllegalArgumentException("visitId is mandatory.");
        }
        Visit visit = visitRepository.findById(visitId);
        if (visit == null) {
            throw new ResourceNotFoundException("Visit not found with ID: " + visitId);
        }
        if (visit.getCustomer() == null || !com.tallerwebi.shared.SecurityUtils.isSameUser(
                visit.getCustomer(), customer, com.tallerwebi.shared.SecurityUtils.getCurrentUserSub(), customer.getEmail())) {
            throw new UnauthorizedVisitException("The visit does not belong to the authenticated customer.");
        }
        return reviewRepository.findByVisit(visit).stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Override
    public List<ReviewResponseDTO> getVisitReviews(UUID visitId) {
        Visit visit = visitRepository.findById(visitId);
        if (visit == null) {
            throw new ResourceNotFoundException("Visit not found with ID: " + visitId);
        }
        return reviewRepository.findByVisit(visit).stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    private ReviewResponseDTO mapToResponseDTO(Review r) {
        String menuItemName = (r.getMenuItem() != null && r.getMenuItem().getProduct() != null)
                ? r.getMenuItem().getProduct().getName() : null;
        UUID branchId = (r.getVisit() != null && r.getVisit().getBranch() != null)
                ? r.getVisit().getBranch().getId() : null;
        String branchName = (r.getVisit() != null && r.getVisit().getBranch() != null)
                ? r.getVisit().getBranch().getName() : null;

        return ReviewResponseDTO.builder()
                .id(r.getId())
                .visitId(r.getVisit() != null ? r.getVisit().getId() : null)
                .menuItemId(r.getMenuItem() != null ? r.getMenuItem().getId() : null)
                .menuItemName(menuItemName)
                .branchId(branchId)
                .branchName(branchName)
                .rating(r.getRating())
                .comment(r.getComment())
                .photoUrl(r.getPhotoUrl())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
