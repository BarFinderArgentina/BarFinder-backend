package com.tallerwebi.search;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.branch.BranchAddress;
import com.tallerwebi.branch.MenuItem;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.product.Product;
import com.tallerwebi.search.dto.*;
import com.tallerwebi.visit.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SearchServiceImplTest {

    @Mock
    private SearchRepository searchRepositoryMock;

    @Mock
    private ReviewRepository reviewRepositoryMock;

    @InjectMocks
    private SearchServiceImpl searchService;

    private UUID branchAId;
    private UUID branchBId;
    private Branch branchA;
    private Branch branchB;
    private Brand brand;

    @BeforeEach
    void setUp() {
        searchService.setMeanWeight(0.70);
        searchService.setWeakestItemWeight(0.30);
        searchService.setMinimumConfidenceVotes(15.0);

        brand = Brand.builder().id(UUID.randomUUID()).name("Temple Brand").build();

        branchAId = UUID.randomUUID();
        branchA = Branch.builder()
                .id(branchAId)
                .name("Temple Palermo")
                .brand(brand)
                .address(BranchAddress.builder().addressText("Costa Rica 4567").locality("Palermo").build())
                .build();

        branchBId = UUID.randomUUID();
        branchB = Branch.builder()
                .id(branchBId)
                .name("Temple Recoleta")
                .brand(brand)
                .address(BranchAddress.builder().addressText("Junín 1234").locality("Recoleta").build())
                .build();

        lenient().when(reviewRepositoryMock.getGlobalAverageRating()).thenReturn(4.2);
    }

    @Test
    @DisplayName("Paso 31: Single Item - branchSearchScore es igual al confidenceScore del único ítem")
    void testSearch_SingleItem_ScoreEqualsItemConfidence() {
        Product prod = Product.builder().id(UUID.randomUUID()).name("Negroni").normalizedName("negroni").brand(brand).build();
        MenuItem mi = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(prod).price(8500.0)
                .active(true).available(true).outOfStock(false)
                .averageRating(4.9).ratingsCount(326L).build();

        when(searchRepositoryMock.findCandidateBranchIdsMatchingAllTerms(List.of("negroni")))
                .thenReturn(List.of(branchAId));
        when(searchRepositoryMock.findCandidateMenuItemsForBranches(eq(List.of(branchAId)), any()))
                .thenReturn(List.of(mi));

        SearchRequestDTO request = SearchRequestDTO.builder().items(List.of("Negroni")).page(0).size(10).build();
        SearchResponseDTO response = searchService.search(request);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getResults().size());

        BranchSearchResultDTO result = response.getResults().get(0);
        assertTrue(result.isCompleteConfidence());
        assertEquals(1, result.getMatchedItems().size());
        assertEquals("Negroni", result.getMatchedItems().get(0).getProductName());

        Double expectedConfidence = result.getMatchedItems().get(0).getConfidenceScore();
        assertNotNull(expectedConfidence);
        assertEquals(expectedConfidence, result.getBranchSearchScore(), "Con 1 ítem, branchSearchScore == confidenceScore");
    }

    @Test
    @DisplayName("Paso 10 & 32: Semántica AND estricta - solo devuelve Branch que tenga TODOS los términos")
    void testSearch_StrictAndSemantics() {
        // Query: ["Negroni", "Hamburguesa"]
        // Repository simula que solo branchA cumple ambos términos
        when(searchRepositoryMock.findCandidateBranchIdsMatchingAllTerms(List.of("negroni", "hamburguesa")))
                .thenReturn(List.of(branchAId));

        Product p1 = Product.builder().id(UUID.randomUUID()).name("Negroni").normalizedName("negroni").build();
        Product p2 = Product.builder().id(UUID.randomUUID()).name("Hamburguesa Doble").normalizedName("hamburguesa doble").build();

        MenuItem mi1 = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(p1).price(8000.0)
                .active(true).available(true).outOfStock(false).averageRating(4.8).ratingsCount(50L).build();
        MenuItem mi2 = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(p2).price(12000.0)
                .active(true).available(true).outOfStock(false).averageRating(4.6).ratingsCount(40L).build();

        when(searchRepositoryMock.findCandidateMenuItemsForBranches(eq(List.of(branchAId)), any()))
                .thenReturn(List.of(mi1, mi2));

        SearchRequestDTO request = SearchRequestDTO.builder().items(List.of("Negroni", "Hamburguesa")).build();
        SearchResponseDTO response = searchService.search(request);

        assertEquals(1, response.getTotalElements());
        assertEquals(branchAId, response.getResults().get(0).getBranchId());
        assertEquals(2, response.getResults().get(0).getMatchedItems().size());
    }

    @Test
    @DisplayName("Paso 33: Búsqueda con 3 items exige los tres productos simultáneamente")
    void testSearch_ThreeItems_RequiresAllThree() {
        when(searchRepositoryMock.findCandidateBranchIdsMatchingAllTerms(List.of("negroni", "hamburguesa", "papas")))
                .thenReturn(List.of(branchAId));

        Product p1 = Product.builder().id(UUID.randomUUID()).name("Negroni").normalizedName("negroni").build();
        Product p2 = Product.builder().id(UUID.randomUUID()).name("Hamburguesa").normalizedName("hamburguesa").build();
        Product p3 = Product.builder().id(UUID.randomUUID()).name("Papas Rústicas").normalizedName("papas rusticas").build();

        MenuItem mi1 = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(p1).price(8000.0).active(true).available(true).outOfStock(false).build();
        MenuItem mi2 = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(p2).price(12000.0).active(true).available(true).outOfStock(false).build();
        MenuItem mi3 = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(p3).price(5000.0).active(true).available(true).outOfStock(false).build();

        when(searchRepositoryMock.findCandidateMenuItemsForBranches(eq(List.of(branchAId)), any()))
                .thenReturn(List.of(mi1, mi2, mi3));

        SearchRequestDTO request = SearchRequestDTO.builder().items(List.of("Negroni", "Hamburguesa", "Papas")).build();
        SearchResponseDTO response = searchService.search(request);

        assertEquals(1, response.getTotalElements());
        assertEquals(3, response.getResults().get(0).getMatchedItems().size());
        assertEquals(3, response.getResults().get(0).getRequestedItemsCount());
    }

    @Test
    @DisplayName("Paso 35: Deduplicación de tokens repetidos tras normalización en el servicio")
    void testSearch_DeduplicatesTokens() {
        when(searchRepositoryMock.findCandidateBranchIdsMatchingAllTerms(List.of("negroni")))
                .thenReturn(Collections.emptyList());

        SearchRequestDTO request = SearchRequestDTO.builder().items(List.of("Negroni", " negróni ", "NEGRONI")).build();
        SearchResponseDTO response = searchService.search(request);

        assertEquals(1, response.getQuery().getNormalizedItems().size());
        assertEquals("negroni", response.getQuery().getNormalizedItems().get(0));
        verify(searchRepositoryMock).findCandidateBranchIdsMatchingAllTerms(List.of("negroni"));
    }

    @Test
    @DisplayName("Paso 14 & 39: Prioridad de MatchType EXACT > PREFIX > PARTIAL")
    void testSearch_MatchTypePriority_ExactBeatsPrefixAndPartial() {
        when(searchRepositoryMock.findCandidateBranchIdsMatchingAllTerms(List.of("negroni")))
                .thenReturn(List.of(branchAId));

        Product exactProd = Product.builder().id(UUID.randomUUID()).name("Negroni").normalizedName("negroni").build();
        Product prefixProd = Product.builder().id(UUID.randomUUID()).name("Negroni Clásico").normalizedName("negroni clasico").build();
        Product partialProd = Product.builder().id(UUID.randomUUID()).name("Cóctel estilo Negroni").normalizedName("coctel estilo negroni").build();

        MenuItem miExact = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(exactProd).price(8000.0)
                .active(true).available(true).outOfStock(false).averageRating(4.0).ratingsCount(5L).build();
        MenuItem miPrefix = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(prefixProd).price(8500.0)
                .active(true).available(true).outOfStock(false).averageRating(4.9).ratingsCount(500L).build(); // mayor rating pero menor matchType
        MenuItem miPartial = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(partialProd).price(9000.0)
                .active(true).available(true).outOfStock(false).averageRating(5.0).ratingsCount(100L).build();

        when(searchRepositoryMock.findCandidateMenuItemsForBranches(eq(List.of(branchAId)), any()))
                .thenReturn(List.of(miPrefix, miExact, miPartial));

        SearchRequestDTO request = SearchRequestDTO.builder().items(List.of("Negroni")).build();
        SearchResponseDTO response = searchService.search(request);

        assertEquals(1, response.getTotalElements());
        MatchedSearchItemDTO matched = response.getResults().get(0).getMatchedItems().get(0);
        assertEquals("Negroni", matched.getProductName());
        assertEquals(MatchType.EXACT, matched.getMatchType(), "Debe elegir EXACT por sobre PREFIX y PARTIAL");
    }

    @Test
    @DisplayName("Paso 15 & 40: Mismo MatchType - desempate por confidenceScore DESC")
    void testSearch_SameMatchType_PicksHigherConfidenceScore() {
        when(searchRepositoryMock.findCandidateBranchIdsMatchingAllTerms(List.of("hamburguesa")))
                .thenReturn(List.of(branchAId));

        Product p1 = Product.builder().id(UUID.randomUUID()).name("Hamburguesa Doble").normalizedName("hamburguesa doble").build();
        Product p2 = Product.builder().id(UUID.randomUUID()).name("Hamburguesa Bacon").normalizedName("hamburguesa bacon").build();

        MenuItem miDoble = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(p1).price(12000.0)
                .active(true).available(true).outOfStock(false).averageRating(4.8).ratingsCount(200L).build(); // Score ~4.75
        MenuItem miBacon = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(p2).price(11000.0)
                .active(true).available(true).outOfStock(false).averageRating(4.3).ratingsCount(20L).build(); // Score ~4.25

        when(searchRepositoryMock.findCandidateMenuItemsForBranches(eq(List.of(branchAId)), any()))
                .thenReturn(List.of(miBacon, miDoble));

        SearchRequestDTO request = SearchRequestDTO.builder().items(List.of("Hamburguesa")).build();
        SearchResponseDTO response = searchService.search(request);

        MatchedSearchItemDTO matched = response.getResults().get(0).getMatchedItems().get(0);
        assertEquals("Hamburguesa Doble", matched.getProductName(), "Debe elegir el producto con mayor confidenceScore");
    }

    @Test
    @DisplayName("Paso 18, 19 & 41: Ranking de Consistencia - Branch A (4.8, 4.8) supera a Branch B (5.0, 4.0)")
    void testSearch_ConsistencyRanking_RewardsBalancedBranch() {
        when(searchRepositoryMock.findCandidateBranchIdsMatchingAllTerms(List.of("negroni", "hamburguesa")))
                .thenReturn(List.of(branchAId, branchBId));

        // Branch A: ambos con 4.8 y alto volumen -> confidence ~4.8
        Product aP1 = Product.builder().id(UUID.randomUUID()).name("Negroni").normalizedName("negroni").build();
        Product aP2 = Product.builder().id(UUID.randomUUID()).name("Hamburguesa").normalizedName("hamburguesa").build();
        MenuItem aMi1 = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(aP1).price(8000.0)
                .active(true).available(true).outOfStock(false).averageRating(4.8).ratingsCount(1000L).build();
        MenuItem aMi2 = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(aP2).price(12000.0)
                .active(true).available(true).outOfStock(false).averageRating(4.8).ratingsCount(1000L).build();

        // Branch B: Negroni 5.0 pero Hamburguesa 4.0 -> media 4.5, mínimo 4.0 -> score ~4.35
        Product bP1 = Product.builder().id(UUID.randomUUID()).name("Negroni").normalizedName("negroni").build();
        Product bP2 = Product.builder().id(UUID.randomUUID()).name("Hamburguesa").normalizedName("hamburguesa").build();
        MenuItem bMi1 = MenuItem.builder().id(UUID.randomUUID()).branch(branchB).product(bP1).price(8000.0)
                .active(true).available(true).outOfStock(false).averageRating(5.0).ratingsCount(1000L).build();
        MenuItem bMi2 = MenuItem.builder().id(UUID.randomUUID()).branch(branchB).product(bP2).price(12000.0)
                .active(true).available(true).outOfStock(false).averageRating(4.0).ratingsCount(1000L).build();

        when(searchRepositoryMock.findCandidateMenuItemsForBranches(any(), any()))
                .thenReturn(List.of(aMi1, aMi2, bMi1, bMi2));

        SearchRequestDTO request = SearchRequestDTO.builder().items(List.of("Negroni", "Hamburguesa")).build();
        SearchResponseDTO response = searchService.search(request);

        assertEquals(2, response.getResults().size());

        BranchSearchResultDTO firstResult = response.getResults().get(0);
        BranchSearchResultDTO secondResult = response.getResults().get(1);

        assertEquals(branchAId, firstResult.getBranchId(), "Branch A debe ganar por consistencia balanceada");
        assertEquals(branchBId, secondResult.getBranchId(), "Branch B queda detrás por penalización de su ítem más débil (4.0)");

        assertTrue(firstResult.getBranchSearchScore() > secondResult.getBranchSearchScore());
    }

    @Test
    @DisplayName("Paso 22, 23 & 42: Partial confidence - Branch con ítem sin reviews se clasifica en Tier 2 y no desplaza a Tier 1")
    void testSearch_PartialConfidence_Tier2BehindTier1() {
        when(searchRepositoryMock.findCandidateBranchIdsMatchingAllTerms(List.of("negroni", "hamburguesa")))
                .thenReturn(List.of(branchAId, branchBId));

        // Branch A: Negroni con reviews (4.8), pero Hamburguesa sin opiniones (null, 0) -> Tier 2
        Product aP1 = Product.builder().id(UUID.randomUUID()).name("Negroni").normalizedName("negroni").build();
        Product aP2 = Product.builder().id(UUID.randomUUID()).name("Hamburguesa").normalizedName("hamburguesa").build();
        MenuItem aMi1 = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(aP1).price(8000.0)
                .active(true).available(true).outOfStock(false).averageRating(4.8).ratingsCount(100L).build();
        MenuItem aMi2 = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(aP2).price(12000.0)
                .active(true).available(true).outOfStock(false).averageRating(null).ratingsCount(0L).build();

        // Branch B: ambos con reviews reales -> Tier 1
        Product bP1 = Product.builder().id(UUID.randomUUID()).name("Negroni").normalizedName("negroni").build();
        Product bP2 = Product.builder().id(UUID.randomUUID()).name("Hamburguesa").normalizedName("hamburguesa").build();
        MenuItem bMi1 = MenuItem.builder().id(UUID.randomUUID()).branch(branchB).product(bP1).price(8000.0)
                .active(true).available(true).outOfStock(false).averageRating(4.1).ratingsCount(20L).build();
        MenuItem bMi2 = MenuItem.builder().id(UUID.randomUUID()).branch(branchB).product(bP2).price(12000.0)
                .active(true).available(true).outOfStock(false).averageRating(4.2).ratingsCount(20L).build();

        when(searchRepositoryMock.findCandidateMenuItemsForBranches(any(), any()))
                .thenReturn(List.of(aMi1, aMi2, bMi1, bMi2));

        SearchRequestDTO request = SearchRequestDTO.builder().items(List.of("Negroni", "Hamburguesa")).build();
        SearchResponseDTO response = searchService.search(request);

        assertEquals(2, response.getResults().size());

        BranchSearchResultDTO topResult = response.getResults().get(0);
        BranchSearchResultDTO secondResult = response.getResults().get(1);

        assertEquals(branchBId, topResult.getBranchId(), "Branch B con completeConfidence = true debe rankear en Tier 1 primero");
        assertTrue(topResult.isCompleteConfidence());
        assertNotNull(topResult.getBranchSearchScore());

        assertEquals(branchAId, secondResult.getBranchId(), "Branch A con 1 ítem sin reviews se incluye en Tier 2");
        assertFalse(secondResult.isCompleteConfidence());
        assertNull(secondResult.getBranchSearchScore(), "Un Branch sin completeConfidence no tiene score inventado");
        assertEquals(1, secondResult.getReviewedItemsCount());
    }

    @Test
    @DisplayName("Paso 43: Branch con 0 reviews en todos sus productos se incluye en Tier 2 con score null")
    void testSearch_ZeroReviews_IncludedInTier2WithNullScore() {
        when(searchRepositoryMock.findCandidateBranchIdsMatchingAllTerms(List.of("negroni")))
                .thenReturn(List.of(branchAId));

        Product p = Product.builder().id(UUID.randomUUID()).name("Negroni").normalizedName("negroni").build();
        MenuItem mi = MenuItem.builder().id(UUID.randomUUID()).branch(branchA).product(p).price(8000.0)
                .active(true).available(true).outOfStock(false).averageRating(null).ratingsCount(0L).build();

        when(searchRepositoryMock.findCandidateMenuItemsForBranches(any(), any()))
                .thenReturn(List.of(mi));

        SearchRequestDTO request = SearchRequestDTO.builder().items(List.of("Negroni")).build();
        SearchResponseDTO response = searchService.search(request);

        assertEquals(1, response.getResults().size());
        BranchSearchResultDTO res = response.getResults().get(0);
        assertFalse(res.isCompleteConfidence());
        assertEquals(0, res.getReviewedItemsCount());
        assertNull(res.getBranchSearchScore());
    }

    @Test
    @DisplayName("Paso 26 & 44: Paginación determinista sin elementos duplicados ni saltos")
    void testSearch_Pagination() {
        UUID b1 = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID b2 = UUID.fromString("00000000-0000-0000-0000-000000000002");
        UUID b3 = UUID.fromString("00000000-0000-0000-0000-000000000003");

        Branch br1 = Branch.builder().id(b1).name("Bar Alpha").brand(brand).build();
        Branch br2 = Branch.builder().id(b2).name("Bar Beta").brand(brand).build();
        Branch br3 = Branch.builder().id(b3).name("Bar Gamma").brand(brand).build();

        when(searchRepositoryMock.findCandidateBranchIdsMatchingAllTerms(List.of("negroni")))
                .thenReturn(List.of(b1, b2, b3));

        Product p = Product.builder().id(UUID.randomUUID()).name("Negroni").normalizedName("negroni").build();
        MenuItem mi1 = MenuItem.builder().id(UUID.randomUUID()).branch(br1).product(p).price(8000.0).active(true).available(true).outOfStock(false).averageRating(4.9).ratingsCount(100L).build();
        MenuItem mi2 = MenuItem.builder().id(UUID.randomUUID()).branch(br2).product(p).price(8000.0).active(true).available(true).outOfStock(false).averageRating(4.8).ratingsCount(100L).build();
        MenuItem mi3 = MenuItem.builder().id(UUID.randomUUID()).branch(br3).product(p).price(8000.0).active(true).available(true).outOfStock(false).averageRating(4.7).ratingsCount(100L).build();

        when(searchRepositoryMock.findCandidateMenuItemsForBranches(any(), any()))
                .thenReturn(List.of(mi1, mi2, mi3));

        // Página 0, tamaño 2 -> debe devolver Alpha y Beta
        SearchResponseDTO page0 = searchService.search(SearchRequestDTO.builder().items(List.of("Negroni")).page(0).size(2).build());
        assertEquals(3, page0.getTotalElements());
        assertEquals(2, page0.getTotalPages());
        assertEquals(2, page0.getResults().size());
        assertEquals(b1, page0.getResults().get(0).getBranchId());
        assertEquals(b2, page0.getResults().get(1).getBranchId());

        // Página 1, tamaño 2 -> debe devolver Gamma
        SearchResponseDTO page1 = searchService.search(SearchRequestDTO.builder().items(List.of("Negroni")).page(1).size(2).build());
        assertEquals(3, page1.getTotalElements());
        assertEquals(2, page1.getTotalPages());
        assertEquals(1, page1.getResults().size());
        assertEquals(b3, page1.getResults().get(0).getBranchId());
    }

    @Test
    @DisplayName("Paso 45: Búsqueda sin coincidencias retorna 200 OK con lista vacía y totalElements = 0")
    void testSearch_NoResults_ReturnsEmptyList() {
        when(searchRepositoryMock.findCandidateBranchIdsMatchingAllTerms(List.of("caviar", "champagne")))
                .thenReturn(Collections.emptyList());

        SearchRequestDTO request = SearchRequestDTO.builder().items(List.of("Caviar", "Champagne")).build();
        SearchResponseDTO response = searchService.search(request);

        assertNotNull(response);
        assertEquals(0L, response.getTotalElements());
        assertEquals(0, response.getTotalPages());
        assertTrue(response.getResults().isEmpty());
    }

    @Test
    @DisplayName("Paso 20: Validación de configuración de pesos (meanWeight + weakestItemWeight == 1.0)")
    void testValidateWeights_ThrowsIfInvalid() {
        searchService.setMeanWeight(0.50);
        searchService.setWeakestItemWeight(0.30); // suma 0.80 != 1.0

        assertThrows(IllegalStateException.class, () -> searchService.validateWeights());
    }
}
