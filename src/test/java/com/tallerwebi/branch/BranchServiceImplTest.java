package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.*;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.brand.BrandRepository;
import com.tallerwebi.product.Product;
import com.tallerwebi.product.ProductCategory;
import com.tallerwebi.product.ProductRepository;
import com.tallerwebi.product.ProductType;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.Manager;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
public class BranchServiceImplTest {

    @Mock
    private BranchRepository branchRepositoryMock;
    @Mock
    private UserRepository userRepositoryMock;
    @Mock
    private ProductRepository productRepositoryMock;
    @Mock
    private BrandRepository brandRepositoryMock;

    @InjectMocks
    private BranchServiceImpl branchService;

    private Owner owner;
    private Brand brand;
    private Branch branch;
    private BranchRequestDTO requestDTO;

    @BeforeEach
    public void setUp() {
        owner = new Owner();
        owner.setId(UUID.randomUUID());
        owner.setEmail("owner@bar.com");

        brand = new Brand();
        brand.setId(UUID.randomUUID());
        brand.setOwner(owner);

        branch = new Branch();
        branch.setId(UUID.randomUUID());
        branch.setName("Branch 1");
        branch.setBrand(brand);
        branch.setCapacity(50L);
        branch.setAcceptsReservations(true);

        BranchAddress address = new BranchAddress();
        address.setAddressText("Main St 123");
        address.setLocality("Palermo");
        address.setLatitude(-34.6037);
        address.setLongitude(-58.3816);
        branch.setAddress(address);

        requestDTO = new BranchRequestDTO();
        requestDTO.setName("Branch 1");
        requestDTO.setCapacity(50L);
        requestDTO.setAcceptsReservations(true);
        requestDTO.setVibeTags(List.of("Rock", "Beer"));
        requestDTO.setAddressText("Main St 123");
        requestDTO.setLocality("Palermo");
        requestDTO.setLatitude(-34.6037);
        requestDTO.setLongitude(-58.3816);
    }

    @Test
    public void testCreateBranchSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(branchRepositoryMock.save(any(Branch.class))).thenReturn(branch);

        BranchResponseDTO response = branchService.createBranch(requestDTO, "owner@bar.com");

        assertNotNull(response);
        assertEquals("Branch 1", response.getName());
        assertEquals("Main St 123", response.getAddressText());
    }

    @Test
    public void testCreateBranchNotOwnerThrows() {
        when(userRepositoryMock.findByEmail("notowner@bar.com")).thenReturn(new Customer());
        assertThrows(RuntimeException.class, () -> branchService.createBranch(requestDTO, "notowner@bar.com"));
    }

    @Test
    public void testCreateBranchBrandNotFoundThrows() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> branchService.createBranch(requestDTO, "owner@bar.com"));
    }

    @Test
    public void testGetBranchesSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(branchRepositoryMock.findByBrand(brand)).thenReturn(List.of(branch));

        List<BranchResponseDTO> list = branchService.getBranches("owner@bar.com");
        assertEquals(1, list.size());
    }

    @Test
    public void testGetBranchesBrandNullReturnsEmpty() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(null);

        List<BranchResponseDTO> list = branchService.getBranches("owner@bar.com");
        assertTrue(list.isEmpty());
    }

    @Test
    public void testGetMenuForEditingSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);

        Product product = new Product();
        product.setId(UUID.randomUUID());
        product.setName("IPA Beer");
        product.setDescription("Cold craft beer");

        when(productRepositoryMock.findByBrand(brand)).thenReturn(List.of(product));

        List<MenuItemResponseDTO> menu = branchService.getMenuForEditing(branch.getId(), "owner@bar.com");
        assertEquals(1, menu.size());
        assertEquals("IPA Beer", menu.get(0).getName());
    }

    @Test
    public void testGetMenuForEditingBranchNotFoundThrows() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(null);

        assertThrows(RuntimeException.class, () -> branchService.getMenuForEditing(branch.getId(), "owner@bar.com"));
    }

    @Test
    public void testEditBranchSuccess() {
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);
        when(branchRepositoryMock.update(any(Branch.class))).thenReturn(branch);

        BranchResponseDTO updated = branchService.editBranch(branch.getId(), requestDTO, "owner@bar.com");
        assertNotNull(updated);
    }

    @Test
    public void testEditBranchAccessDeniedThrows() {
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);

        assertThrows(RuntimeException.class, () -> branchService.editBranch(branch.getId(), requestDTO, "otherowner@bar.com"));
    }

    @Test
    public void testSaveBranchMenuSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);

        assertDoesNotThrow(() -> branchService.saveBranchMenu(branch.getId(), new MenuEditRequestDTO(), "owner@bar.com"));
    }

    @Test
    public void testSearchByProductOrderedByRating() {
        MenuItem item = new MenuItem();
        item.setBranch(branch);

        Product p = new Product();
        p.setName("Burger");
        item.setProduct(p);
        item.setPrice(15.0);

        when(branchRepositoryMock.searchByProductOrderedByRating("burger")).thenReturn(List.of(item));

        List<ItemSearchResultDTO> results = branchService.searchByProductOrderedByRating("burger");
        assertEquals(1, results.size());
        assertEquals("Burger", results.get(0).getProductName());

        assertTrue(branchService.searchByProductOrderedByRating("").isEmpty());
    }

    @Test
    public void testUpdateOutOfStockStatusAndValidateManager() {
        when(userRepositoryMock.findByEmail("manager@bar.com")).thenReturn(new Manager());

        MenuItemResponseDTO res = branchService.updateOutOfStockStatus(UUID.randomUUID(), true, "manager@bar.com");
        assertNotNull(res);

        ManagerValidationResponseDTO val = branchService.validateManagerRole("manager@bar.com");
        assertTrue(val.isManager());

        when(userRepositoryMock.findByEmail("cust@bar.com")).thenReturn(new Customer());
        ManagerValidationResponseDTO valCust = branchService.validateManagerRole("cust@bar.com");
        assertFalse(valCust.isManager());

        assertTrue(branchService.getActiveMenuForManager("manager@bar.com").isEmpty());
    }

    @Test
    @DisplayName("getBranchMenu retorna la lista de MenuItem de la sucursal")
    public void testGetBranchMenuSuccess() {
        UUID branchId = branch.getId();
        when(branchRepositoryMock.findById(branchId)).thenReturn(branch);

        MenuItem item = MenuItem.builder()
                .id(UUID.randomUUID())
                .branch(branch)
                .product(Product.builder().id(UUID.randomUUID()).name("Negroni").category(ProductCategory.BEBIDA).type(ProductType.INDIVIDUAL).build())
                .price(1500.0)
                .active(true)
                .available(true)
                .outOfStock(false)
                .build();

        when(branchRepositoryMock.findMenuByBranch(branchId)).thenReturn(List.of(item));

        List<MenuItemResponseDTO> menu = branchService.getBranchMenu(branchId);

        assertNotNull(menu);
        assertEquals(1, menu.size());
        assertEquals("Negroni", menu.get(0).getName());
        assertEquals(1500.0, menu.get(0).getPrice());
        assertEquals(item.getId(), menu.get(0).getId());
    }

    @Test
    @DisplayName("getBranchMenu con branch inexistente lanza ResourceNotFoundException")
    public void testGetBranchMenuNotFoundThrows() {
        UUID branchId = UUID.randomUUID();
        when(branchRepositoryMock.findById(branchId)).thenReturn(null);

        assertThrows(com.tallerwebi.shared.exception.ResourceNotFoundException.class, () ->
                branchService.getBranchMenu(branchId));
    }
}
