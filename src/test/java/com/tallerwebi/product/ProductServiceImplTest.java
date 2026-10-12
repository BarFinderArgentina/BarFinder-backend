package com.tallerwebi.product;

import com.tallerwebi.brand.Brand;
import com.tallerwebi.brand.BrandRepository;
import com.tallerwebi.product.dto.ProductRequestDTO;
import com.tallerwebi.product.dto.ProductResponseDTO;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    public void testCreateProductSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(productRepositoryMock.save(any(Product.class))).thenReturn(product);

        ProductResponseDTO res = productService.createProduct(requestDTO, "owner@bar.com");

        assertNotNull(res);
        assertEquals("Craft IPA", res.getName());
    }

    @Test
    public void testCreateProductNotOwnerThrows() {
        when(userRepositoryMock.findByEmail("cust@bar.com")).thenReturn(new Customer());
        assertThrows(RuntimeException.class, () -> productService.createProduct(requestDTO, "cust@bar.com"));
    }

    @Test
    public void testCreateProductBrandNotFoundThrows() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> productService.createProduct(requestDTO, "owner@bar.com"));
    }

    @Test
    public void testGetProductsByOwnerSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(productRepositoryMock.findByBrand(brand)).thenReturn(List.of(product));

        List<ProductResponseDTO> list = productService.getProductsByOwner("owner@bar.com");
        assertEquals(1, list.size());
    }

    @Test
    public void testGetProductsByOwnerNotOwnerThrows() {
        when(userRepositoryMock.findByEmail("cust@bar.com")).thenReturn(new Customer());
        assertThrows(RuntimeException.class, () -> productService.getProductsByOwner("cust@bar.com"));
    }

    @Test
    public void testGetProductsByOwnerBrandNullReturnsEmpty() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(null);

        List<ProductResponseDTO> list = productService.getProductsByOwner("owner@bar.com");
        assertTrue(list.isEmpty());
    }

    @Test
    public void testFindById() {
        UUID id = UUID.randomUUID();
        when(productRepositoryMock.findById(id)).thenReturn(product);

        Product found = productService.findById(id);
        assertEquals(product, found);
    }
}
