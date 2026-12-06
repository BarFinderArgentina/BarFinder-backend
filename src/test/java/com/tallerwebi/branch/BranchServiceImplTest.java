package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.AssignManagerRequestDTO;
import com.tallerwebi.branch.dto.BranchRequestDTO;
import com.tallerwebi.branch.dto.BranchResponseDTO;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.brand.BrandRepository;
import com.tallerwebi.shared.exception.ConflictException;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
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
import org.springframework.security.access.AccessDeniedException;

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
    private BrandRepository brandRepositoryMock;
    @Mock
    private com.tallerwebi.reservation.ReservationRepository reservationRepositoryMock;
    @Mock
    private MenuRepository menuRepositoryMock;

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
        branch.setQrToken(UUID.randomUUID().toString());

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
    @DisplayName("createBranch genera qrToken automáticamente y retorna DTO con datos completos")
    public void testCreateBranchSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(branchRepositoryMock.save(any(Branch.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BranchResponseDTO response = branchService.createBranch(requestDTO, "owner@bar.com");

        assertNotNull(response);
        assertEquals("Branch 1", response.getName());
        assertEquals("Main St 123", response.getAddressText());
        assertEquals(EstablishmentType.BAR, response.getEstablishmentType());
        assertNotNull(response.getQrToken(), "qrToken debe ser autogenerado y no nulo");
        assertFalse(response.getQrToken().isBlank());
        assertEquals(brand.getId(), response.getBrandId());
    }

    @Test
    @DisplayName("createBranch guarda establishmentType explícito cuando viene informado")
    public void testCreateBranchWithExplicitEstablishmentType() {
        requestDTO.setEstablishmentType(EstablishmentType.BREWERY);
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(branchRepositoryMock.save(any(Branch.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BranchResponseDTO response = branchService.createBranch(requestDTO, "owner@bar.com");

        assertNotNull(response);
        assertEquals(EstablishmentType.BREWERY, response.getEstablishmentType());
    }

    @Test
    @DisplayName("editBranch actualiza establishmentType cuando viene informado y lo conserva cuando es null")
    public void testEditBranchEstablishmentTypeUpdateAndPreserve() {
        branch.setEstablishmentType(EstablishmentType.BREWERY);
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);
        when(branchRepositoryMock.update(any(Branch.class))).thenAnswer(inv -> inv.getArgument(0));

        // 1. establishmentType == null -> conserva BREWERY
        requestDTO.setEstablishmentType(null);
        BranchResponseDTO preserved = branchService.editBranch(branch.getId(), requestDTO, "owner@bar.com");
        assertEquals(EstablishmentType.BREWERY, preserved.getEstablishmentType());
        assertEquals(EstablishmentType.BREWERY, branch.getEstablishmentType());

        // 2. establishmentType informado -> actualiza a RESTAURANT
        requestDTO.setEstablishmentType(EstablishmentType.RESTAURANT);
        BranchResponseDTO updated = branchService.editBranch(branch.getId(), requestDTO, "owner@bar.com");
        assertEquals(EstablishmentType.RESTAURANT, updated.getEstablishmentType());
        assertEquals(EstablishmentType.RESTAURANT, branch.getEstablishmentType());
    }

    @Test
    @DisplayName("createBranch con usuario no Owner lanza AccessDeniedException (HTTP 403)")
    public void testCreateBranchNotOwnerThrows() {
        when(userRepositoryMock.findByEmail("notowner@bar.com")).thenReturn(new Customer());
        assertThrows(AccessDeniedException.class, () -> branchService.createBranch(requestDTO, "notowner@bar.com"));
    }

    @Test
    @DisplayName("createBranch con Brand inexistente lanza ResourceNotFoundException (HTTP 404)")
    public void testCreateBranchBrandNotFoundThrows() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> branchService.createBranch(requestDTO, "owner@bar.com"));
    }

    @Test
    @DisplayName("getBranches exitoso retorna lista")
    public void testGetBranchesSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(branchRepositoryMock.findByBrand(brand)).thenReturn(List.of(branch));

        List<BranchResponseDTO> list = branchService.getBranches("owner@bar.com");
        assertEquals(1, list.size());
    }

    @Test
    @DisplayName("getBranches con marca null retorna lista vacía")
    public void testGetBranchesBrandNullReturnsEmpty() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(null);

        List<BranchResponseDTO> list = branchService.getBranches("owner@bar.com");
        assertTrue(list.isEmpty());
    }

    @Test
    @DisplayName("editBranch exitoso actualiza y retorna DTO")
    public void testEditBranchSuccess() {
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);
        when(branchRepositoryMock.update(any(Branch.class))).thenReturn(branch);

        BranchResponseDTO updated = branchService.editBranch(branch.getId(), requestDTO, "owner@bar.com");
        assertNotNull(updated);
    }

    @Test
    @DisplayName("editBranch con ID inexistente lanza ResourceNotFoundException (HTTP 404)")
    public void testEditBranchNotFoundThrows() {
        UUID randomId = UUID.randomUUID();
        when(branchRepositoryMock.findById(randomId)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> branchService.editBranch(randomId, requestDTO, "owner@bar.com"));
    }

    @Test
    @DisplayName("editBranch con usuario no autorizado lanza AccessDeniedException (HTTP 403)")
    public void testEditBranchAccessDeniedThrows() {
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);

        assertThrows(AccessDeniedException.class, () -> branchService.editBranch(branch.getId(), requestDTO, "otherowner@bar.com"));
    }

    @Test
    @DisplayName("assignManager exitoso asigna el encargado y actualiza la sucursal")
    public void testAssignManagerSuccess() {
        AssignManagerRequestDTO assignReq = AssignManagerRequestDTO.builder()
                .managerEmail("manager@bar.com")
                .build();

        Manager manager = new Manager();
        manager.setEmail("manager@bar.com");

        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);
        when(userRepositoryMock.findByEmail("manager@bar.com")).thenReturn(manager);
        when(branchRepositoryMock.findByManager(manager)).thenReturn(List.of());
        when(branchRepositoryMock.update(branch)).thenReturn(branch);

        BranchResponseDTO res = branchService.assignManager(branch.getId(), assignReq, "owner@bar.com");

        assertNotNull(res);
        verify(branchRepositoryMock).update(branch);
        assertEquals("manager@bar.com", branch.getManager().getEmail());
    }

    @Test
    @DisplayName("assignManager con sucursal inexistente lanza ResourceNotFoundException (HTTP 404)")
    public void testAssignManagerBranchNotFound() {
        UUID randomId = UUID.randomUUID();
        AssignManagerRequestDTO assignReq = AssignManagerRequestDTO.builder()
                .managerEmail("manager@bar.com")
                .build();

        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(branchRepositoryMock.findById(randomId)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class,
                () -> branchService.assignManager(randomId, assignReq, "owner@bar.com"));
    }

    @Test
    @DisplayName("assignManager con usuario no dueño lanza AccessDeniedException (HTTP 403)")
    public void testAssignManagerAccessDenied() {
        AssignManagerRequestDTO assignReq = AssignManagerRequestDTO.builder()
                .managerEmail("manager@bar.com")
                .build();

        when(userRepositoryMock.findByEmail("other@bar.com")).thenReturn(new Owner());
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);

        assertThrows(AccessDeniedException.class,
                () -> branchService.assignManager(branch.getId(), assignReq, "other@bar.com"));
    }

    @Test
    @DisplayName("assignManager con usuario destino inexistente lanza ResourceNotFoundException (HTTP 404)")
    public void testAssignManagerTargetNotFound() {
        AssignManagerRequestDTO assignReq = AssignManagerRequestDTO.builder()
                .managerEmail("unknown@bar.com")
                .build();

        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);
        when(userRepositoryMock.findByEmail("unknown@bar.com")).thenReturn(null);

        assertThrows(ResourceNotFoundException.class,
                () -> branchService.assignManager(branch.getId(), assignReq, "owner@bar.com"));
    }

    @Test
    @DisplayName("assignManager con usuario destino no Manager lanza IllegalArgumentException")
    public void testAssignManagerTargetNotManager() {
        AssignManagerRequestDTO assignReq = AssignManagerRequestDTO.builder()
                .managerEmail("cust@bar.com")
                .build();

        Customer customer = new Customer();
        customer.setEmail("cust@bar.com");

        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);
        when(userRepositoryMock.findByEmail("cust@bar.com")).thenReturn(customer);

        assertThrows(IllegalArgumentException.class,
                () -> branchService.assignManager(branch.getId(), assignReq, "owner@bar.com"));
    }

    @Test
    @DisplayName("assignManager con manager en otra marca lanza ConflictException (HTTP 409)")
    public void testAssignManagerInOtherBrandThrowsConflict() {
        AssignManagerRequestDTO assignReq = AssignManagerRequestDTO.builder()
                .managerEmail("manager@bar.com")
                .build();

        Manager manager = new Manager();
        manager.setEmail("manager@bar.com");

        Brand otherBrand = new Brand();
        otherBrand.setId(UUID.randomUUID());
        Branch otherBranch = new Branch();
        otherBranch.setBrand(otherBrand);

        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);
        when(userRepositoryMock.findByEmail("manager@bar.com")).thenReturn(manager);
        when(branchRepositoryMock.findByManager(manager)).thenReturn(List.of(otherBranch));

        assertThrows(ConflictException.class,
                () -> branchService.assignManager(branch.getId(), assignReq, "owner@bar.com"));
    }

    @Test
    @DisplayName("removeManager exitoso remueve el encargado de la sucursal")
    public void testRemoveManagerSuccess() {
        Manager manager = new Manager();
        manager.setEmail("manager@bar.com");
        branch.setManager(manager);

        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);

        branchService.removeManager(branch.getId(), "owner@bar.com");

        assertNull(branch.getManager());
        verify(branchRepositoryMock).update(branch);
    }

    @Test
    @DisplayName("removeManager con sucursal inexistente lanza ResourceNotFoundException (HTTP 404)")
    public void testRemoveManagerNotFound() {
        UUID randomId = UUID.randomUUID();
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(branchRepositoryMock.findById(randomId)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class,
                () -> branchService.removeManager(randomId, "owner@bar.com"));
    }

    @Test
    @DisplayName("getPublicBranchById retorna datos publicos")
    public void testGetPublicBranchByIdSuccess() {
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);

        com.tallerwebi.branch.dto.PublicBranchResponseDTO res = branchService.getPublicBranchById(branch.getId());
        assertNotNull(res);
        assertEquals(branch.getId(), res.getId());
        assertEquals(branch.getName(), res.getName());
    }

    @Test
    @DisplayName("getPublicBranchById sucursal eliminada lanza ResourceNotFoundException (404)")
    public void testGetPublicBranchByIdDeletedThrowsNotFound() {
        branch.setDeleted(true);
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);

        assertThrows(ResourceNotFoundException.class, () -> branchService.getPublicBranchById(branch.getId()));
    }

    @Test
    @DisplayName("deleteBranch con reservas futuras activas lanza ConflictException (409)")
    public void testDeleteBranchWithFutureReservationsThrowsConflict() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(branchRepositoryMock.findByIdForUpdate(branch.getId())).thenReturn(branch);
        when(reservationRepositoryMock.countFutureActiveByBranch(eq(branch), any())).thenReturn(2L);

        assertThrows(ConflictException.class, () -> branchService.deleteBranch(branch.getId(), "owner@bar.com"));
    }

    @Test
    @DisplayName("deleteBranch sin reservas futuras realiza baja logica en cascada")
    public void testDeleteBranchSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(branchRepositoryMock.findByIdForUpdate(branch.getId())).thenReturn(branch);
        when(reservationRepositoryMock.countFutureActiveByBranch(eq(branch), any())).thenReturn(0L);

        MenuItem item = MenuItem.builder().id(UUID.randomUUID()).active(true).available(true).build();
        MenuSection section = MenuSection.builder().items(List.of(item)).build();
        Menu menu = Menu.builder().id(UUID.randomUUID()).branch(branch).isActive(true).deleted(false).sections(List.of(section)).build();
        when(menuRepositoryMock.findByBranchId(branch.getId())).thenReturn(List.of(menu));

        branchService.deleteBranch(branch.getId(), "owner@bar.com");

        assertTrue(branch.getDeleted());
        assertNull(branch.getManager());
        assertTrue(menu.getDeleted());
        assertFalse(menu.getIsActive());
        assertFalse(item.getActive());
        assertFalse(item.getAvailable());
        verify(branchRepositoryMock).update(branch);
        verify(menuRepositoryMock).update(menu);
        verify(menuRepositoryMock).updateItem(item);
    }

    @Test
    @DisplayName("getSchedules devuelve franjas ordenadas por dayOfWeek y openTime")
    public void testGetSchedulesOrderedSuccess() {
        when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);

        com.tallerwebi.shared.Schedule s1 = com.tallerwebi.shared.Schedule.builder()
                .id(UUID.randomUUID())
                .branch(branch)
                .dayOfWeek(java.time.DayOfWeek.SATURDAY)
                .openTime(java.time.LocalTime.of(19, 0))
                .closeTime(java.time.LocalTime.of(2, 0))
                .build();
        com.tallerwebi.shared.Schedule s2 = com.tallerwebi.shared.Schedule.builder()
                .id(UUID.randomUUID())
                .branch(branch)
                .dayOfWeek(java.time.DayOfWeek.FRIDAY)
                .openTime(java.time.LocalTime.of(20, 0))
                .closeTime(java.time.LocalTime.of(3, 0))
                .build();
        com.tallerwebi.shared.Schedule s3 = com.tallerwebi.shared.Schedule.builder()
                .id(UUID.randomUUID())
                .branch(branch)
                .dayOfWeek(java.time.DayOfWeek.FRIDAY)
                .openTime(java.time.LocalTime.of(12, 0))
                .closeTime(java.time.LocalTime.of(16, 0))
                .build();

        when(branchRepositoryMock.findSchedulesByBranch(branch)).thenReturn(List.of(s1, s2, s3));

        List<com.tallerwebi.branch.dto.ScheduleResponseDTO> result = branchService.getSchedules(branch.getId());

        assertEquals(3, result.size());
        assertEquals(java.time.DayOfWeek.FRIDAY, result.get(0).getDayOfWeek());
        assertEquals(java.time.LocalTime.of(12, 0), result.get(0).getOpenTime());
        assertEquals(java.time.DayOfWeek.FRIDAY, result.get(1).getDayOfWeek());
        assertEquals(java.time.LocalTime.of(20, 0), result.get(1).getOpenTime());
        assertEquals(java.time.DayOfWeek.SATURDAY, result.get(2).getDayOfWeek());
    }

    @Test
    @DisplayName("updateSchedules rechaza openTime == closeTime y solapamientos (incluyendo spillover trasnoche)")
    public void testUpdateSchedulesValidationAndAntiIdor() {
        org.springframework.security.oauth2.jwt.Jwt jwt = org.springframework.security.oauth2.jwt.Jwt.withTokenValue("tok")
                .header("alg", "none")
                .claim("sub", "owner@bar.com")
                .claim("email", "owner@bar.com")
                .build();
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken(jwt));

        try {
            when(branchRepositoryMock.findById(branch.getId())).thenReturn(branch);

            // 1. Duración cero (openTime == closeTime)
            com.tallerwebi.branch.dto.UpdateBranchSchedulesRequestDTO zeroReq =
                    com.tallerwebi.branch.dto.UpdateBranchSchedulesRequestDTO.builder()
                            .schedules(List.of(
                                    com.tallerwebi.branch.dto.ScheduleItemRequestDTO.builder()
                                            .dayOfWeek(java.time.DayOfWeek.MONDAY)
                                            .openTime(java.time.LocalTime.of(18, 0))
                                            .closeTime(java.time.LocalTime.of(18, 0))
                                            .build()
                            )).build();
            assertThrows(IllegalArgumentException.class, () -> branchService.updateSchedules(branch.getId(), zeroReq));

            // 2. Solapamiento trasnoche: Viernes 18:00-03:00 con Sabado 02:00-10:00
            com.tallerwebi.branch.dto.UpdateBranchSchedulesRequestDTO overlapReq =
                    com.tallerwebi.branch.dto.UpdateBranchSchedulesRequestDTO.builder()
                            .schedules(List.of(
                                    com.tallerwebi.branch.dto.ScheduleItemRequestDTO.builder()
                                            .dayOfWeek(java.time.DayOfWeek.FRIDAY)
                                            .openTime(java.time.LocalTime.of(18, 0))
                                            .closeTime(java.time.LocalTime.of(3, 0))
                                            .build(),
                                    com.tallerwebi.branch.dto.ScheduleItemRequestDTO.builder()
                                            .dayOfWeek(java.time.DayOfWeek.SATURDAY)
                                            .openTime(java.time.LocalTime.of(2, 0))
                                            .closeTime(java.time.LocalTime.of(10, 0))
                                            .build()
                            )).build();
            assertThrows(IllegalArgumentException.class, () -> branchService.updateSchedules(branch.getId(), overlapReq));

            // 3. Reemplazo exitoso
            when(branchRepositoryMock.saveSchedule(any())).thenAnswer(inv -> inv.getArgument(0));
            com.tallerwebi.branch.dto.UpdateBranchSchedulesRequestDTO validReq =
                    com.tallerwebi.branch.dto.UpdateBranchSchedulesRequestDTO.builder()
                            .schedules(List.of(
                                    com.tallerwebi.branch.dto.ScheduleItemRequestDTO.builder()
                                            .dayOfWeek(java.time.DayOfWeek.FRIDAY)
                                            .openTime(java.time.LocalTime.of(18, 0))
                                            .closeTime(java.time.LocalTime.of(3, 0))
                                            .build()
                            )).build();
            List<com.tallerwebi.branch.dto.ScheduleResponseDTO> saved = branchService.updateSchedules(branch.getId(), validReq);
            assertEquals(1, saved.size());
            verify(branchRepositoryMock).deleteSchedulesByBranch(branch);

            // 4. Anti-IDOR con otro usuario no autorizado
            org.springframework.security.oauth2.jwt.Jwt strangerJwt = org.springframework.security.oauth2.jwt.Jwt.withTokenValue("tok2")
                    .header("alg", "none")
                    .claim("sub", "stranger@bar.com")
                    .claim("email", "stranger@bar.com")
                    .build();
            org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(
                    new org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken(strangerJwt));
            assertThrows(AccessDeniedException.class, () -> branchService.updateSchedules(branch.getId(), validReq));
        } finally {
            org.springframework.security.core.context.SecurityContextHolder.clearContext();
        }
    }
}
