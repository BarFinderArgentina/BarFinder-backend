package com.tallerwebi.search;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.branch.MenuItem;
import com.tallerwebi.search.dto.*;
import com.tallerwebi.visit.ConfidenceScoreCalculator;
import com.tallerwebi.visit.ReviewRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service("searchService")
@Transactional(readOnly = true)
public class SearchServiceImpl implements SearchService {

    private final SearchRepository searchRepository;
    private final ReviewRepository reviewRepository;
    private Clock clock = Clock.systemDefaultZone();

    @Value("${barfinder.search.score.mean-weight:0.70}")
    private double meanWeight = 0.70;

    @Value("${barfinder.search.score.weakest-item-weight:0.30}")
    private double weakestItemWeight = 0.30;

    @Value("${barfinder.ratings.minimum-confidence-votes:15}")
    private double minimumConfidenceVotes = 15.0;

    @Autowired
    public SearchServiceImpl(SearchRepository searchRepository, ReviewRepository reviewRepository) {
        this.searchRepository = searchRepository;
        this.reviewRepository = reviewRepository;
    }

    public void setMeanWeight(double meanWeight) {
        this.meanWeight = meanWeight;
    }

    public void setWeakestItemWeight(double weakestItemWeight) {
        this.weakestItemWeight = weakestItemWeight;
    }

    public void setMinimumConfidenceVotes(double minimumConfidenceVotes) {
        this.minimumConfidenceVotes = minimumConfidenceVotes;
    }

    void setClock(Clock clock) {
        this.clock = clock != null ? clock : Clock.systemDefaultZone();
    }

    @PostConstruct
    public void validateWeights() {
        if (Math.abs((meanWeight + weakestItemWeight) - 1.0) > 0.0001) {
            throw new IllegalStateException("Search weights must sum to 1.0 (meanWeight + weakestItemWeight)");
        }
    }

    @Override
    public SearchResponseDTO search(SearchRequestDTO request) {
        validateRequest(request);

        List<String> rawItems = request.getItems();
        List<String> normalizedTokens = SearchNormalizer.normalizeAndDeduplicate(rawItems);
        if (normalizedTokens.isEmpty()) {
            throw new IllegalArgumentException("At least one valid non-empty search term is required.");
        }

        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? Math.min(request.getSize(), 100) : 20;

        SearchQuerySummaryDTO querySummary = SearchQuerySummaryDTO.builder()
                .requestedItems(rawItems)
                .normalizedItems(normalizedTokens)
                .build();

        // 1. Encontrar IDs de Branch que contienen TODOS los términos buscados
        List<UUID> candidateBranchIds = searchRepository.findCandidateBranchIdsMatchingAllTerms(normalizedTokens);
        if (candidateBranchIds.isEmpty()) {
            return SearchResponseDTO.builder()
                    .query(querySummary)
                    .page(page)
                    .size(size)
                    .totalElements(0L)
                    .totalPages(0)
                    .results(Collections.emptyList())
                    .build();
        }

        // 2. Traer en un solo lote todos los MenuItems elegibles para los branches candidatos
        List<MenuItem> candidateMenuItems = searchRepository.findCandidateMenuItemsForBranches(candidateBranchIds, normalizedTokens);

        // 3. Obtener el promedio global C de la plataforma para confidence scoring
        Double globalAvg = reviewRepository.getGlobalAverageRating();

        // Agrupar items por Branch (filtrando solo menús vigentes en el horario actual)
        LocalTime now = LocalTime.now(clock);
        Map<UUID, List<MenuItem>> itemsByBranch = candidateMenuItems.stream()
                .filter(mi -> mi.getBranch() != null)
                .filter(mi -> mi.getMenuSection() == null
                        || mi.getMenuSection().getMenu() == null
                        || mi.getMenuSection().getMenu().isAvailableAt(now))
                .collect(Collectors.groupingBy(mi -> mi.getBranch().getId()));

        List<BranchSearchResultDTO> branchResults = new ArrayList<>();

        for (UUID branchId : candidateBranchIds) {
            List<MenuItem> branchItems = itemsByBranch.getOrDefault(branchId, Collections.emptyList());
            if (branchItems.isEmpty()) {
                continue;
            }

            Branch branch = branchItems.get(0).getBranch();
            List<MatchedSearchItemDTO> matchedItems = new ArrayList<>();
            boolean matchesAll = true;

            for (String token : normalizedTokens) {
                // Encontrar el mejor MenuItem para este token dentro del branch
                MatchedSearchItemDTO bestMatch = findBestMenuItemForToken(branchItems, token, rawItems, globalAvg);
                if (bestMatch == null) {
                    matchesAll = false;
                    break;
                }
                matchedItems.add(bestMatch);
            }

            if (!matchesAll || matchedItems.size() != normalizedTokens.size()) {
                continue;
            }

            // Calcular score de consistencia del Branch
            BranchSearchResultDTO resultDTO = buildBranchSearchResult(branch, matchedItems, normalizedTokens.size());
            branchResults.add(resultDTO);
        }

        // 4. Ordenamiento jerárquico por Tiers
        branchResults.sort(getBranchRankingComparator());

        // 5. Paginación determinista
        long totalElements = branchResults.size();
        int totalPages = totalElements > 0 ? (int) Math.ceil((double) totalElements / size) : 0;
        int fromIndex = Math.min(page * size, (int) totalElements);
        int toIndex = Math.min(fromIndex + size, (int) totalElements);
        List<BranchSearchResultDTO> pagedList = branchResults.subList(fromIndex, toIndex);

        return SearchResponseDTO.builder()
                .query(querySummary)
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .results(pagedList)
                .build();
    }

    private void validateRequest(SearchRequestDTO request) {
        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Search items list cannot be null or empty.");
        }
        boolean hasValidTerm = request.getItems().stream()
                .anyMatch(item -> item != null && !item.trim().isEmpty());
        if (!hasValidTerm) {
            throw new IllegalArgumentException("Search terms cannot be all blank.");
        }
        if (request.getPage() != null && request.getPage() < 0) {
            throw new IllegalArgumentException("Page index cannot be negative.");
        }
        if (request.getSize() != null && request.getSize() <= 0) {
            throw new IllegalArgumentException("Page size must be greater than zero.");
        }
    }

    private MatchedSearchItemDTO findBestMenuItemForToken(
            List<MenuItem> branchItems,
            String normalizedToken,
            List<String> rawItems,
            Double globalAvg) {

        List<EvaluatedCandidate> candidates = new ArrayList<>();

        for (MenuItem mi : branchItems) {
            if (mi.getProduct() == null) {
                continue;
            }
            String normProd = mi.getProduct().getNormalizedName();
            if (normProd == null || normProd.isBlank()) {
                normProd = SearchNormalizer.normalize(mi.getProduct().getName());
            }

            MatchType matchType = MatchType.determine(normProd, normalizedToken);
            if (matchType != null) {
                Double confidence = ConfidenceScoreCalculator.calculate(
                        mi.getAverageRating(),
                        mi.getRatingsCount(),
                        globalAvg,
                        minimumConfidenceVotes
                );
                candidates.add(new EvaluatedCandidate(mi, matchType, confidence));
            }
        }

        if (candidates.isEmpty()) {
            return null;
        }

        // Prioridad 1: MatchType (EXACT > PREFIX > PARTIAL)
        // Prioridad 2: confidenceScore DESC
        // Prioridad 3: averageRating DESC
        // Prioridad 4: ratingsCount DESC
        // Prioridad 5: productName ASC
        // Prioridad 6: menuItemId UUID tie-breaker
        candidates.sort((c1, c2) -> {
            int typeComp = c1.matchType.compareTo(c2.matchType); // EXACT (0) < PREFIX (1) < PARTIAL (2)
            if (typeComp != 0) {
                return typeComp;
            }

            int confComp = compareDoubleDesc(c1.confidenceScore, c2.confidenceScore);
            if (confComp != 0) {
                return confComp;
            }

            int avgComp = compareDoubleDesc(c1.menuItem.getAverageRating(), c2.menuItem.getAverageRating());
            if (avgComp != 0) {
                return avgComp;
            }

            Long r1 = c1.menuItem.getRatingsCount() != null ? c1.menuItem.getRatingsCount() : 0L;
            Long r2 = c2.menuItem.getRatingsCount() != null ? c2.menuItem.getRatingsCount() : 0L;
            int countComp = Long.compare(r2, r1);
            if (countComp != 0) {
                return countComp;
            }

            String name1 = c1.menuItem.getProduct() != null ? c1.menuItem.getProduct().getName() : "";
            String name2 = c2.menuItem.getProduct() != null ? c2.menuItem.getProduct().getName() : "";
            int nameComp = String.CASE_INSENSITIVE_ORDER.compare(name1, name2);
            if (nameComp != 0) {
                return nameComp;
            }

            return c1.menuItem.getId().compareTo(c2.menuItem.getId());
        });

        EvaluatedCandidate best = candidates.get(0);

        // Buscar queryTerm original que originó este normalizedToken
        String originalTerm = rawItems.stream()
                .filter(t -> t != null && SearchNormalizer.normalize(t).equals(normalizedToken))
                .findFirst()
                .orElse(normalizedToken);

        return MatchedSearchItemDTO.builder()
                .queryTerm(originalTerm)
                .normalizedQueryTerm(normalizedToken)
                .menuItemId(best.menuItem.getId())
                .productId(best.menuItem.getProduct() != null ? best.menuItem.getProduct().getId() : null)
                .productName(best.menuItem.getProduct() != null ? best.menuItem.getProduct().getName() : null)
                .price(best.menuItem.getPrice())
                .matchType(best.matchType)
                .averageRating(best.menuItem.getAverageRating())
                .ratingsCount(best.menuItem.getRatingsCount() != null ? best.menuItem.getRatingsCount() : 0L)
                .confidenceScore(best.confidenceScore)
                .build();
    }

    private BranchSearchResultDTO buildBranchSearchResult(
            Branch branch,
            List<MatchedSearchItemDTO> matchedItems,
            int requestedCount) {

        int reviewedCount = (int) matchedItems.stream()
                .filter(it -> it.getConfidenceScore() != null)
                .count();

        boolean completeConfidence = (reviewedCount == requestedCount && requestedCount > 0);
        Double branchSearchScore = null;

        if (completeConfidence) {
            if (requestedCount == 1) {
                branchSearchScore = matchedItems.get(0).getConfidenceScore();
            } else {
                double meanScore = matchedItems.stream()
                        .mapToDouble(MatchedSearchItemDTO::getConfidenceScore)
                        .average()
                        .orElse(0.0);
                double weakestScore = matchedItems.stream()
                        .mapToDouble(MatchedSearchItemDTO::getConfidenceScore)
                        .min()
                        .orElse(0.0);
                branchSearchScore = (meanWeight * meanScore) + (weakestItemWeight * weakestScore);
            }
        }

        String addressText = branch.getAddress() != null ? branch.getAddress().getAddressText() : null;
        String locality = branch.getAddress() != null ? branch.getAddress().getLocality() : null;

        return BranchSearchResultDTO.builder()
                .branchId(branch.getId())
                .branchName(branch.getName())
                .address(addressText)
                .locality(locality)
                .completeConfidence(completeConfidence)
                .reviewedItemsCount(reviewedCount)
                .requestedItemsCount(requestedCount)
                .branchSearchScore(branchSearchScore)
                .matchedItems(matchedItems)
                .build();
    }

    private Comparator<BranchSearchResultDTO> getBranchRankingComparator() {
        return (b1, b2) -> {
            // Tier 1 (completeConfidence) siempre rankea antes que Tier 2
            if (b1.isCompleteConfidence() != b2.isCompleteConfidence()) {
                return b1.isCompleteConfidence() ? -1 : 1;
            }

            if (b1.isCompleteConfidence()) {
                // Tier 1: branchSearchScore DESC
                int scoreComp = Double.compare(b2.getBranchSearchScore(), b1.getBranchSearchScore());
                if (scoreComp != 0) {
                    return scoreComp;
                }
            } else {
                // Tier 2:
                // 1. reviewedItemsCount DESC
                int countComp = Integer.compare(b2.getReviewedItemsCount(), b1.getReviewedItemsCount());
                if (countComp != 0) {
                    return countComp;
                }

                // 2. Promedio de confidenceScores disponibles DESC
                double avg1 = b1.getMatchedItems().stream()
                        .filter(it -> it.getConfidenceScore() != null)
                        .mapToDouble(MatchedSearchItemDTO::getConfidenceScore)
                        .average().orElse(-1.0);
                double avg2 = b2.getMatchedItems().stream()
                        .filter(it -> it.getConfidenceScore() != null)
                        .mapToDouble(MatchedSearchItemDTO::getConfidenceScore)
                        .average().orElse(-1.0);
                int avgComp = Double.compare(avg2, avg1);
                if (avgComp != 0) {
                    return avgComp;
                }
            }

            // Tie-breaker 1: Branch.name ASC (estable)
            String name1 = b1.getBranchName() != null ? b1.getBranchName() : "";
            String name2 = b2.getBranchName() != null ? b2.getBranchName() : "";
            int nameComp = String.CASE_INSENSITIVE_ORDER.compare(name1, name2);
            if (nameComp != 0) {
                return nameComp;
            }

            // Tie-breaker 2: Branch.id UUID ASC (determinista)
            return b1.getBranchId().compareTo(b2.getBranchId());
        };
    }

    private static int compareDoubleDesc(Double d1, Double d2) {
        if (d1 == null && d2 == null) {
            return 0;
        }
        if (d1 == null) {
            return 1;
        }
        if (d2 == null) {
            return -1;
        }
        return Double.compare(d2, d1);
    }

    private record EvaluatedCandidate(
            MenuItem menuItem,
            MatchType matchType,
            Double confidenceScore
    ) {}
}
