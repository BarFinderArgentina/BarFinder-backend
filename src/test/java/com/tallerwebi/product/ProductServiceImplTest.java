package com.tallerwebi.product;

import com.tallerwebi.brand.Brand;
import com.tallerwebi.brand.BrandRepository;
import com.tallerwebi.product.dto.ProductRequestDTO;
import com.tallerwebi.product.dto.ProductResponseDTO;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepositoryMock;
    @Mock
    private BrandRepository brandRepositoryMock;
    @Mock
    private UserRepository userRepositoryMock;

    @InjectMocks
    private ProductServiceImpl productService;

    private Owner owner;
    private Brand brand;
    private Product product;
    private ProductRequestDTO requestDTO;

    @BeforeEach
    public void setUp() {
        owner = new Owner();
        owner.setEmail("owner@bar.com");

        brand = new Brand();
        brand.setId(UUID.randomUUID());
        brand.setOwner(owner);

        product = Product.builder()
                .id(UUID.randomUUID())
                .name("Craft IPA")
                .description("Tasty IPA")
                .category(ProductCategory.DRINK)
                .type(ProductType.INDIVIDUAL)
                .brand(brand)
                .build();

        requestDTO = new ProductRequestDTO();
        requestDTO.setName("Craft IPA");
        requestDTO.setDescription("Tasty IPA");
        requestDTO.setCategory(ProductCategory.DRINK);
        requestDTO.setType(ProductType.INDIVIDUAL);
    }

    @Test
    @DisplayName("createProduct exitoso retorna DTO")
    public void testCreateProductSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(productRepositoryMock.save(any(Product.class))).thenReturn(product);

        ProductResponseDTO res = productService.createProduct(requestDTO, "owner@bar.com");

        assertNotNull(res);
        assertEquals("Craft IPA", res.getName());
    }

    @Test
    @DisplayName("createProduct con usuario no Owner lanza AccessDeniedException (HTTP 403)")
    public void testCreateProductNotOwnerThrows() {
        when(userRepositoryMock.findByEmail("cust@bar.com")).thenReturn(new Customer());
        assertThrows(AccessDeniedException.class, () -> productService.createProduct(requestDTO, "cust@bar.com"));
    }

    @Test
    @DisplayName("createProduct con Brand inexistente lanza ResourceNotFoundException (HTTP 404)")
    public void testCreateProductBrandNotFoundThrows() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> productService.createProduct(requestDTO, "owner@bar.com"));
    }

    @Test
    @DisplayName("getProductsByOwner exitoso retorna lista")
    public void testGetProductsByOwnerSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(productRepositoryMock.findByBrand(brand)).thenReturn(List.of(product));

        List<ProductResponseDTO> list = productService.getProductsByOwner("owner@bar.com");
        assertEquals(1, list.size());
    }

    @Test
    @DisplayName("getProductsByOwner con usuario no Owner lanza AccessDeniedException (HTTP 403)")
    public void testGetProductsByOwnerNotOwnerThrows() {
        when(userRepositoryMock.findByEmail("cust@bar.com")).thenReturn(new Customer());
        assertThrows(AccessDeniedException.class, () -> productService.getProductsByOwner("cust@bar.com"));
    }

    @Test
    @DisplayName("getProductsByOwner cuando Brand es null retorna lista vacía")
    public void testGetProductsByOwnerBrandNullReturnsEmpty() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(null);

        List<ProductResponseDTO> list = productService.getProductsByOwner("owner@bar.com");
        assertTrue(list.isEmpty());
    }

    @Test
    @DisplayName("findById retorna el producto correspondiente")
    public void testFindById() {
        UUID id = UUID.randomUUID();
        when(productRepositoryMock.findById(id)).thenReturn(product);

        Product found = productService.findById(id);
        assertEquals(product, found);
    }

    @Test
    @DisplayName("getProductById exitoso retorna DTO para owner autenticado")
    public void testGetProductByIdSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(productRepositoryMock.findById(product.getId())).thenReturn(product);

        ProductResponseDTO res = productService.getProductById(product.getId(), "owner@bar.com");
        assertNotNull(res);
        assertEquals(product.getId(), res.getId());
    }

    @Test
    @DisplayName("getProductById con producto de otra marca lanza AccessDeniedException (HTTP 403)")
    public void testGetProductByIdAntiIdorThrowsAccessDenied() {
        Owner anotherOwner = new Owner();
        anotherOwner.setEmail("attacker@bar.com");
        Brand otherBrand = new Brand();
        otherBrand.setId(UUID.randomUUID());
        when(userRepositoryMock.findByEmail("attacker@bar.com")).thenReturn(anotherOwner);
        when(brandRepositoryMock.findByOwner(anotherOwner)).thenReturn(otherBrand);
        when(productRepositoryMock.findById(product.getId())).thenReturn(product);

        assertThrows(AccessDeniedException.class, () ->
                productService.getProductById(product.getId(), "attacker@bar.com"));
    }

    @Test
    @DisplayName("getProductById con producto eliminado lanza ResourceNotFoundException (404)")
    public void testGetProductByIdDeletedThrowsNotFound() {
        product.setDeleted(true);
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(productRepositoryMock.findById(product.getId())).thenReturn(product);

        assertThrows(ResourceNotFoundException.class, () ->
                productService.getProductById(product.getId(), "owner@bar.com"));
    }

    @Test
    @DisplayName("updateProduct exitoso actualiza campos y re-normaliza busqueda")
    public void testUpdateProductSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(productRepositoryMock.findById(product.getId())).thenReturn(product);
        when(productRepositoryMock.update(any(Product.class))).thenReturn(product);

        ProductRequestDTO updateDTO = new ProductRequestDTO();
        updateDTO.setName("IPA Renovada");
        updateDTO.setDescription("Nueva receta");
        updateDTO.setCategory(ProductCategory.DRINK);
        updateDTO.setType(ProductType.INDIVIDUAL);

        ProductResponseDTO res = productService.updateProduct(product.getId(), updateDTO, "owner@bar.com");
        assertNotNull(res);
        assertEquals("IPA Renovada", product.getName());
        assertEquals("ipa renovada", product.getNormalizedName());
    }

    @Test
    @DisplayName("deleteProduct baja logica exitosa y desactiva MenuItems asociados")
    public void testDeleteProductSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(productRepositoryMock.findById(product.getId())).thenReturn(product);

        com.tallerwebi.branch.MenuItem item = com.tallerwebi.branch.MenuItem.builder()
                .id(UUID.randomUUID())
                .active(true)
                .available(true)
                .product(product)
                .build();

        when(productRepositoryMock.findMenuItemsByProduct(product)).thenReturn(List.of(item));

        productService.deleteProduct(product.getId(), "owner@bar.com");

        assertTrue(product.getDeleted());
        assertFalse(item.getActive());
        assertFalse(item.getAvailable());
        verify(productRepositoryMock).update(product);
    }
}
