package com.tallerwebi.search;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.branch.MenuItem;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.product.Product;
import com.tallerwebi.product.ProductCategory;
import com.tallerwebi.product.ProductType;
import com.tallerwebi.search.dto.BranchSearchResultDTO;
import com.tallerwebi.search.dto.SearchRequestDTO;
import com.tallerwebi.search.dto.SearchResponseDTO;
import com.tallerwebi.visit.ReviewRepositoryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({
        SearchRepositoryImpl.class,
        ReviewRepositoryImpl.class,
        SearchServiceImpl.class
})
public class SearchMultiItemIntegrationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SearchService searchService;

    private Brand brandA;
    private Brand brandB;
    private Branch branchA;
    private Branch branchB;
    private Branch branchC;

    @BeforeEach
    void setUp() {
        brandA = Brand.builder().name("Brand A").build();
        entityManager.persist(brandA);

        brandB = Brand.builder().name("Brand B").build();
        entityManager.persist(brandB);

        branchA = Branch.builder().name("Branch A").brand(brandA).build();
        entityManager.persist(branchA);

        branchB = Branch.builder().name("Branch B").brand(brandA).build();
        entityManager.persist(branchB);

        branchC = Branch.builder().name("Branch C").brand(brandB).build();
        entityManager.persist(branchC);
    }

    private Product createProduct(Brand brand, String name, ProductCategory cat, ProductType type) {
        Product p = Product.builder()
                .brand(brand)
                .name(name)
                .category(cat)
                .type(type)
                .build();
        return entityManager.persist(p);
    }

    private MenuItem createMenuItem(Branch branch, Product product, Double price, boolean active, boolean available, boolean outOfStock) {
        MenuItem mi = MenuItem.builder()
                .branch(branch)
                .product(product)
                .price(price)
                .active(active)
                .available(available)
                .outOfStock(outOfStock)
                .averageRating(4.5)
                .ratingsCount(10L)
                .build();
        return entityManager.persist(mi);
    }

    @Test
    @DisplayName("Paso 32: Strict AND — Solo Branches con TODOS los términos son devueltos")
    void testStrictAnd_OnlyBranchesWithAllTerms() {
        Product negroniA = createProduct(brandA, "Negroni", ProductCategory.COCKTAILS, ProductType.INDIVIDUAL);
        Product burgerA = createProduct(brandA, "Hamburguesa Clásica", ProductCategory.FOOD, ProductType.INDIVIDUAL);

        // Branch A has Negroni AND Hamburguesa
        createMenuItem(branchA, negroniA, 8500.0, true, true, false);
        createMenuItem(branchA, burgerA, 12000.0, true, true, false);

        // Branch B has Negroni ONLY
        createMenuItem(branchB, negroniA, 8500.0, true, true, false);

        // Branch C has Hamburguesa ONLY
        Product burgerB = createProduct(brandB, "Hamburguesa Doble", ProductCategory.FOOD, ProductType.INDIVIDUAL);
        createMenuItem(branchC, burgerB, 14000.0, true, true, false);

        entityManager.flush();
        entityManager.clear();

        SearchRequestDTO request = new SearchRequestDTO(List.of("Negroni", "Hamburguesa"), 0, 10);
        SearchResponseDTO response = searchService.search(request);

        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getResults().size());
        assertEquals(branchA.getId(), response.getResults().get(0).getBranchId());
        assertEquals(2, response.getResults().get(0).getMatchedItems().size());
    }

    @Test
    @DisplayName("Paso 33: Búsqueda con 3 items — Requiere los 3 de forma estricta")
    void testStrictAnd_ThreeItems() {
        Product p1 = createProduct(brandA, "Negroni", ProductCategory.COCKTAILS, ProductType.INDIVIDUAL);
        Product p2 = createProduct(brandA, "Hamburguesa", ProductCategory.FOOD, ProductType.INDIVIDUAL);
        Product p3 = createProduct(brandA, "Papas Cheddar", ProductCategory.FOOD, ProductType.INDIVIDUAL);

        // Branch A has only 2 items (Negroni, Hamburguesa)
        createMenuItem(branchA, p1, 8000.0, true, true, false);
        createMenuItem(branchA, p2, 11000.0, true, true, false);

        // Branch B has all 3 items (Negroni, Hamburguesa, Papas)
        createMenuItem(branchB, p1, 8000.0, true, true, false);
        createMenuItem(branchB, p2, 11000.0, true, true, false);
        createMenuItem(branchB, p3, 6000.0, true, true, false);

        entityManager.flush();
        entityManager.clear();

        SearchRequestDTO request = new SearchRequestDTO(List.of("Negroni", "Hamburguesa", "Papas"), 0, 10);
        SearchResponseDTO response = searchService.search(request);

        assertEquals(1, response.getTotalElements());
        assertEquals(branchB.getId(), response.getResults().get(0).getBranchId());
        assertEquals(3, response.getResults().get(0).getMatchedItems().size());
    }

    @Test
    @DisplayName("Paso 34 & 6: Búsqueda Accent-Insensitive con diacríticos y normalización en BD")
    void testAccentAndCaseInsensitiveMatching() {
        Product p1 = createProduct(brandA, "Negróni Clásico", ProductCategory.COCKTAILS, ProductType.INDIVIDUAL);
        createMenuItem(branchA, p1, 9000.0, true, true, false);

        entityManager.flush();
        entityManager.clear();

        // Search with uppercase and without accent
        SearchRequestDTO request = new SearchRequestDTO(List.of("  NEGRONI  "), 0, 10);
        SearchResponseDTO response = searchService.search(request);

        assertEquals(1, response.getTotalElements());
        BranchSearchResultDTO result = response.getResults().get(0);
        assertEquals(branchA.getId(), result.getBranchId());
        assertEquals("Negróni Clásico", result.getMatchedItems().get(0).getProductName());
    }

    @Test
    @DisplayName("Paso 36: Distintas Brands con productos independientes con el mismo nombre textual satisfacen el token")
    void testDifferentBrandsWithSameProductName() {
        Product pA = createProduct(brandA, "Negroni", ProductCategory.COCKTAILS, ProductType.INDIVIDUAL);
        Product pB = createProduct(brandB, "Negroni", ProductCategory.COCKTAILS, ProductType.INDIVIDUAL);

        assertNotEquals(pA.getId(), pB.getId());

        createMenuItem(branchA, pA, 8500.0, true, true, false);
        createMenuItem(branchC, pB, 8000.0, true, true, false);

        entityManager.flush();
        entityManager.clear();

        SearchRequestDTO request = new SearchRequestDTO(List.of("Negroni"), 0, 10);
        SearchResponseDTO response = searchService.search(request);

        assertEquals(2, response.getTotalElements());
    }

    @Test
    @DisplayName("Paso 37: MenuItem outOfStock = true NO satisface Search")
    void testOutOfStockExcluded() {
        Product p = createProduct(brandA, "Gin Tonic", ProductCategory.COCKTAILS, ProductType.INDIVIDUAL);
        // outOfStock = true
        createMenuItem(branchA, p, 7000.0, true, true, true);

        entityManager.flush();
        entityManager.clear();

        SearchRequestDTO request = new SearchRequestDTO(List.of("Gin Tonic"), 0, 10);
        SearchResponseDTO response = searchService.search(request);

        assertEquals(0, response.getTotalElements());
        assertTrue(response.getResults().isEmpty());
    }

    @Test
    @DisplayName("Paso 38: MenuItem inactivo o no disponible NO satisface Search")
    void testInactiveOrUnavailableExcluded() {
        Product p1 = createProduct(brandA, "Cerveza IPA", ProductCategory.DRINK, ProductType.INDIVIDUAL);
        Product p2 = createProduct(brandB, "Cerveza Stout", ProductCategory.DRINK, ProductType.INDIVIDUAL);

        // branchA: active = false
        createMenuItem(branchA, p1, 5000.0, false, true, false);
        // branchC: available = false
        createMenuItem(branchC, p2, 5500.0, true, false, false);

        entityManager.flush();
        entityManager.clear();

        SearchResponseDTO r1 = searchService.search(new SearchRequestDTO(List.of("Cerveza IPA"), 0, 10));
        assertEquals(0, r1.getTotalElements());

        SearchResponseDTO r2 = searchService.search(new SearchRequestDTO(List.of("Cerveza Stout"), 0, 10));
        assertEquals(0, r2.getTotalElements());
    }

    @Test
    @DisplayName("Paso 45: Sin resultados devuelve HTTP 200 con lista vacía sin error")
    void testNoResultsReturnsEmptyList() {
        SearchRequestDTO request = new SearchRequestDTO(List.of("ProductoInexistenteTotalmente"), 0, 10);
        SearchResponseDTO response = searchService.search(request);

        assertNotNull(response);
        assertEquals(0, response.getTotalElements());
        assertEquals(0, response.getTotalPages());
        assertTrue(response.getResults().isEmpty());
    }

    @Test
    @DisplayName("Paso 2.5: Menú pausado (isActive = false, deleted = false) queda excluido de Search")
    void testPausedMenu_ExcludedFromSearch() {
        Product p = createProduct(brandA, "Fernet Branca", ProductCategory.DRINK, ProductType.INDIVIDUAL);

        com.tallerwebi.branch.Menu m = com.tallerwebi.branch.Menu.builder()
                .branch(branchA)
                .name("Menú Noche Pausado")
                .isActive(false)
                .deleted(false)
                .build();
        com.tallerwebi.branch.MenuSection s = com.tallerwebi.branch.MenuSection.builder()
                .menu(m)
                .name("Tragos")
                .build();
        MenuItem mi = MenuItem.builder()
                .menuSection(s)
                .product(p)
                .price(4000.0)
                .active(true)
                .available(true)
                .outOfStock(false)
                .averageRating(4.8)
                .ratingsCount(20L)
                .build();
        entityManager.persist(mi);

        entityManager.flush();
        entityManager.clear();

        SearchResponseDTO response = searchService.search(new SearchRequestDTO(List.of("Fernet Branca"), 0, 10));
        assertEquals(0, response.getTotalElements());
        assertTrue(response.getResults().isEmpty());
    }

    @Test
    @DisplayName("Paso 2.5: Menú eliminado (deleted = true) queda excluido de Search")
    void testDeletedMenu_ExcludedFromSearch() {
        Product p = createProduct(brandA, "Mojito Cubano", ProductCategory.DRINK, ProductType.INDIVIDUAL);

        com.tallerwebi.branch.Menu m = com.tallerwebi.branch.Menu.builder()
                .branch(branchA)
                .name("Menú Eliminado")
                .isActive(true)
                .deleted(true)
                .build();
        com.tallerwebi.branch.MenuSection s = com.tallerwebi.branch.MenuSection.builder()
                .menu(m)
                .name("Cocktails")
                .build();
        MenuItem mi = MenuItem.builder()
                .menuSection(s)
                .product(p)
                .price(4500.0)
                .active(true)
                .available(true)
                .outOfStock(false)
                .averageRating(4.9)
                .ratingsCount(15L)
                .build();
        entityManager.persist(mi);

        entityManager.flush();
        entityManager.clear();

        SearchResponseDTO response = searchService.search(new SearchRequestDTO(List.of("Mojito Cubano"), 0, 10));
        assertEquals(0, response.getTotalElements());
        assertTrue(response.getResults().isEmpty());
    }
}
