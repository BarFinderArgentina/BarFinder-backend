package com.tallerwebi.integration;

import com.tallerwebi.auth.AuthServiceCognitoImpl;
import com.tallerwebi.branch.Branch;
import com.tallerwebi.branch.BranchAddress;
import com.tallerwebi.branch.BranchRepositoryImpl;
import com.tallerwebi.branch.BranchService;
import com.tallerwebi.branch.BranchServiceImpl;
import com.tallerwebi.branch.EstablishmentType;
import com.tallerwebi.branch.Menu;
import com.tallerwebi.branch.MenuItem;
import com.tallerwebi.branch.MenuRepositoryImpl;
import com.tallerwebi.branch.MenuService;
import com.tallerwebi.branch.MenuServiceImpl;
import com.tallerwebi.branch.dto.CreateMenuItemRequestDTO;
import com.tallerwebi.branch.dto.CreateMenuRequestDTO;
import com.tallerwebi.branch.dto.CreateMenuSectionRequestDTO;
import com.tallerwebi.branch.dto.MenuDTO;
import com.tallerwebi.branch.dto.MenuItemDTO;
import com.tallerwebi.branch.dto.MenuSectionDTO;
import com.tallerwebi.branch.dto.ScheduleItemRequestDTO;
import com.tallerwebi.branch.dto.ScheduleResponseDTO;
import com.tallerwebi.branch.dto.UpdateBranchSchedulesRequestDTO;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.brand.BrandRepositoryImpl;
import com.tallerwebi.product.Product;
import com.tallerwebi.product.ProductCategory;
import com.tallerwebi.product.ProductRepositoryImpl;
import com.tallerwebi.product.ProductServiceImpl;
import com.tallerwebi.product.ProductType;
import com.tallerwebi.reservation.Reservation;
import com.tallerwebi.reservation.ReservationRepositoryImpl;
import com.tallerwebi.reservation.ReservationService;
import com.tallerwebi.reservation.ReservationServiceImpl;
import com.tallerwebi.reservation.ReservationStatus;
import com.tallerwebi.reservation.dto.ReservationRequestDTO;
import com.tallerwebi.reservation.dto.ReservationResponseDTO;
import com.tallerwebi.shared.exception.ConflictException;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.Manager;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepositoryImpl;
import com.tallerwebi.user.UserService;
import com.tallerwebi.user.UserServiceImpl;
import com.tallerwebi.visit.Review;
import com.tallerwebi.visit.ReviewRepositoryImpl;
import com.tallerwebi.visit.Visit;
import com.tallerwebi.visit.VisitOrigin;
import com.tallerwebi.visit.VisitRepositoryImpl;
import com.tallerwebi.visit.VisitServiceImpl;
import com.tallerwebi.visit.VisitStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import software.amazon.awssdk.awscore.exception.AwsErrorDetails;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminDisableUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminUserGlobalSignOutRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.CognitoIdentityProviderException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@DataJpaTest
@Import({
        ReservationServiceImpl.class,
        ReservationRepositoryImpl.class,
        BranchServiceImpl.class,
        BranchRepositoryImpl.class,
        ProductServiceImpl.class,
        ProductRepositoryImpl.class,
        BrandRepositoryImpl.class,
        MenuServiceImpl.class,
        MenuRepositoryImpl.class,
        UserServiceImpl.class,
        UserRepositoryImpl.class,
        AuthServiceCognitoImpl.class,
        VisitServiceImpl.class,
        VisitRepositoryImpl.class,
        ReviewRepositoryImpl.class
})
public class Step4MvpClosureIntegrationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BranchService branchService;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private MenuService menuService;

    @Autowired
    private UserService userService;

    @MockBean
    private CognitoIdentityProviderClient cognitoClientMock;

    private Owner owner;
    private Manager manager;
    private Customer customer1;
    private Customer customer2;
    private Brand brand;
    private Branch branch;

    @BeforeEach
    void setUp() {
        reset(cognitoClientMock);

        owner = Owner.builder()
                .cognitoId("owner-sub-" + UUID.randomUUID())
                .email("owner@temple.com")
                .username("owner_temple")
                .fullName("Temple Owner")
                .phone("+5491144440000")
                .cuit("20301112229")
                .companyName("Temple S.R.L.")
                .taxStatus("RI")
                .cbu("0170000000000000000001")
                .active(true)
                .deleted(false)
                .build();
        owner = entityManager.persist(owner);

        manager = Manager.builder()
                .cognitoId("manager-sub-" + UUID.randomUUID())
                .email("manager@temple.com")
                .username("manager_temple")
                .fullName("Temple Manager")
                .phone("+5491155550000")
                .cuil("20351112229")
                .contactPhone("+5491155550000")
                .active(true)
                .deleted(false)
                .build();
        manager = entityManager.persist(manager);

        customer1 = Customer.builder()
                .cognitoId("cust1-sub-" + UUID.randomUUID())
                .email("customer1@test.com")
                .username("customer1_user")
                .fullName("Juan Customer")
                .phone("+5491166661111")
                .birthDate(LocalDate.of(1996, 4, 15))
                .active(true)
                .deleted(false)
                .build();
        customer1 = entityManager.persist(customer1);

        customer2 = Customer.builder()
                .cognitoId("cust2-sub-" + UUID.randomUUID())
                .email("customer2@test.com")
                .username("customer2_user")
                .fullName("Maria Customer")
                .phone("+5491166662222")
                .birthDate(LocalDate.of(1998, 8, 20))
                .active(true)
                .deleted(false)
                .build();
        customer2 = entityManager.persist(customer2);

        brand = Brand.builder()
                .name("Temple Craft")
                .owner(owner)
                .build();
        brand = entityManager.persist(brand);

        BranchAddress address = new BranchAddress();
        address.setAddressText("Costa Rica 4677");
        address.setLocality("Palermo");
        address.setLatitude(-34.5885);
        address.setLongitude(-58.4302);

        branch = Branch.builder()
                .name("Temple Palermo")
                .brand(brand)
                .manager(manager)
                .address(address)
                .capacity(6L)
                .acceptsReservations(true)
                .reservationToleranceMinutes(15)
                .qrToken("QR-TEMPLE-PALERMO-401")
                .establishmentType(EstablishmentType.BAR)
                .deleted(false)
                .build();
        branch = entityManager.persist(branch);

        setSecurityContext(owner.getCognitoId(), owner.getEmail(), "ROLE_BAR");
        entityManager.flush();
        entityManager.clear();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void setSecurityContext(String sub, String email, String role) {
        Jwt jwt = Jwt.withTokenValue("mock-jwt-token")
                .header("alg", "none")
                .claim("sub", sub)
                .claim("email", email)
                .claim("cognito:groups", List.of(role))
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new JwtAuthenticationToken(jwt, List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority(role))));
    }

    @Test
    @DisplayName("Paso 4.1: Horarios trasnoche en reservas (viernes 18:00 a 03:00 -> viernes 23:30 OK, sabado 01:30 OK, sabado 04:00 409, lunes 20:00 409)")
    void testOvernightSchedulesInReservations() {
        UpdateBranchSchedulesRequestDTO scheduleReq = UpdateBranchSchedulesRequestDTO.builder()
                .schedules(List.of(
                        ScheduleItemRequestDTO.builder()
                                .dayOfWeek(DayOfWeek.FRIDAY)
                                .openTime(LocalTime.of(18, 0))
                                .closeTime(LocalTime.of(3, 0))
                                .build()
                ))
                .build();

        List<ScheduleResponseDTO> schedules = branchService.updateSchedules(branch.getId(), scheduleReq);
        assertEquals(1, schedules.size());
        assertEquals(DayOfWeek.FRIDAY, schedules.get(0).getDayOfWeek());
        entityManager.flush();
        entityManager.clear();

        LocalDate nextFriday = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.FRIDAY)).plusWeeks(1);
        LocalDate nextSaturday = nextFriday.plusDays(1);
        LocalDate nextMonday = nextFriday.plusDays(3);

        setSecurityContext(customer1.getCognitoId(), customer1.getEmail(), "ROLE_CLIENTE");

        // 1. Reserva viernes 23:30 -> Exito
        ReservationRequestDTO friLateReq = ReservationRequestDTO.builder()
                .branchId(branch.getId())
                .partySize(2)
                .reservationDateTime(LocalDateTime.of(nextFriday, LocalTime.of(23, 30)))
                .build();
        ReservationResponseDTO friRes = reservationService.createReservation(friLateReq, customer1.getEmail());
        assertNotNull(friRes.getId());
        assertEquals(ReservationStatus.PENDING, friRes.getStatus());

        // 2. Reserva sabado 01:30 -> Exito por spillover trasnoche del viernes
        ReservationRequestDTO satEarlyReq = ReservationRequestDTO.builder()
                .branchId(branch.getId())
                .partySize(2)
                .reservationDateTime(LocalDateTime.of(nextSaturday, LocalTime.of(1, 30)))
                .build();
        ReservationResponseDTO satRes = reservationService.createReservation(satEarlyReq, customer1.getEmail());
        assertNotNull(satRes.getId());
        assertEquals(ReservationStatus.PENDING, satRes.getStatus());

        // 3. Reserva sabado 04:00 -> 409 Conflict (cerrado despues de las 03:00)
        ReservationRequestDTO satClosedReq = ReservationRequestDTO.builder()
                .branchId(branch.getId())
                .partySize(2)
                .reservationDateTime(LocalDateTime.of(nextSaturday, LocalTime.of(4, 0)))
                .build();
        ConflictException satClosedEx = assertThrows(ConflictException.class,
                () -> reservationService.createReservation(satClosedReq, customer1.getEmail()));
        assertEquals("Branch is closed at the requested date and time.", satClosedEx.getMessage());

        // 4. Reserva lunes 20:00 sin turno configurado ese dia -> 409 Conflict
        ReservationRequestDTO monClosedReq = ReservationRequestDTO.builder()
                .branchId(branch.getId())
                .partySize(2)
                .reservationDateTime(LocalDateTime.of(nextMonday, LocalTime.of(20, 0)))
                .build();
        ConflictException monClosedEx = assertThrows(ConflictException.class,
                () -> reservationService.createReservation(monClosedReq, customer1.getEmail()));
        assertEquals("Branch is closed at the requested date and time.", monClosedEx.getMessage());
    }

    @Test
    @DisplayName("Paso 4.2: Rechazo de solapamiento de horarios (mismo dia y cruce de medianoche contra el dia siguiente)")
    void testRejectOverlappingSchedulesIncludingOvernightSpillover() {
        // Caso A: Solapamiento en el mismo dia (Viernes 12:00-16:00 y Viernes 15:00-20:00)
        UpdateBranchSchedulesRequestDTO sameDayOverlap = UpdateBranchSchedulesRequestDTO.builder()
                .schedules(List.of(
                        ScheduleItemRequestDTO.builder()
                                .dayOfWeek(DayOfWeek.FRIDAY)
                                .openTime(LocalTime.of(12, 0))
                                .closeTime(LocalTime.of(16, 0))
                                .build(),
                        ScheduleItemRequestDTO.builder()
                                .dayOfWeek(DayOfWeek.FRIDAY)
                                .openTime(LocalTime.of(15, 0))
                                .closeTime(LocalTime.of(20, 0))
                                .build()
                ))
                .build();
        assertThrows(IllegalArgumentException.class,
                () -> branchService.updateSchedules(branch.getId(), sameDayOverlap));

        // Caso B: Solapamiento por cruce de medianoche (Viernes 18:00-03:00 y Sabado 02:00-12:00)
        UpdateBranchSchedulesRequestDTO overnightOverlap = UpdateBranchSchedulesRequestDTO.builder()
                .schedules(List.of(
                        ScheduleItemRequestDTO.builder()
                                .dayOfWeek(DayOfWeek.FRIDAY)
                                .openTime(LocalTime.of(18, 0))
                                .closeTime(LocalTime.of(3, 0))
                                .build(),
                        ScheduleItemRequestDTO.builder()
                                .dayOfWeek(DayOfWeek.SATURDAY)
                                .openTime(LocalTime.of(2, 0))
                                .closeTime(LocalTime.of(12, 0))
                                .build()
                ))
                .build();
        assertThrows(IllegalArgumentException.class,
                () -> branchService.updateSchedules(branch.getId(), overnightOverlap));

        // Caso C: Solapamiento Domingo 20:00-04:00 contra Lunes 02:30-10:00
        UpdateBranchSchedulesRequestDTO sundayToMondayOverlap = UpdateBranchSchedulesRequestDTO.builder()
                .schedules(List.of(
                        ScheduleItemRequestDTO.builder()
                                .dayOfWeek(DayOfWeek.SUNDAY)
                                .openTime(LocalTime.of(20, 0))
                                .closeTime(LocalTime.of(4, 0))
                                .build(),
                        ScheduleItemRequestDTO.builder()
                                .dayOfWeek(DayOfWeek.MONDAY)
                                .openTime(LocalTime.of(2, 30))
                                .closeTime(LocalTime.of(10, 0))
                                .build()
                ))
                .build();
        assertThrows(IllegalArgumentException.class,
                () -> branchService.updateSchedules(branch.getId(), sundayToMondayOverlap));
    }

    @Test
    @DisplayName("Paso 4.3: Baja de Customer cancela sus reservas futuras liberando cupo, anonimiza PII, preserva Visit/Review y llama a Cognito")
    void testCustomerDeletionCancelsFutureReservationsFreesCapacityAnonymizesAndCallsCognito() {
        LocalDateTime futureSlot = LocalDateTime.now().plusDays(3).withHour(21).withMinute(0).withSecond(0);

        // 1. Customer 1 ocupa todo el cupo (6/6) en ese horario
        setSecurityContext(customer1.getCognitoId(), customer1.getEmail(), "ROLE_CLIENTE");
        ReservationRequestDTO req1 = ReservationRequestDTO.builder()
                .branchId(branch.getId())
                .partySize(6)
                .reservationDateTime(futureSlot)
                .build();
        ReservationResponseDTO res1 = reservationService.createReservation(req1, customer1.getEmail());

        // 2. Customer 2 intenta reservar 4 lugares en el mismo horario -> Falla por falta de cupo (409)
        setSecurityContext(customer2.getCognitoId(), customer2.getEmail(), "ROLE_CLIENTE");
        ReservationRequestDTO req2 = ReservationRequestDTO.builder()
                .branchId(branch.getId())
                .partySize(4)
                .reservationDateTime(futureSlot)
                .build();
        assertThrows(ConflictException.class,
                () -> reservationService.createReservation(req2, customer2.getEmail()));

        // 3. Registrar Visit y Review historicas para Customer 1
        Product product = Product.builder()
                .name("Wolf IPA")
                .brand(brand)
                .category(ProductCategory.BEBIDA)
                .type(ProductType.INDIVIDUAL)
                .deleted(false)
                .build();
        product = entityManager.persist(product);

        MenuItem item = MenuItem.builder()
                .branch(branch)
                .product(product)
                .price(4000.0)
                .active(true)
                .available(true)
                .outOfStock(false)
                .build();
        item = entityManager.persist(item);

        Customer managedCust1 = entityManager.find(Customer.class, customer1.getId());
        Visit visit = Visit.builder()
                .branch(entityManager.find(Branch.class, branch.getId()))
                .customer(managedCust1)
                .status(VisitStatus.COMPLETED)
                .origin(VisitOrigin.WALK_IN)
                .visitDate(LocalDateTime.now().minusDays(2))
                .build();
        visit = entityManager.persist(visit);

        Review review = Review.builder()
                .visit(visit)
                .menuItem(item)
                .rating(5)
                .comment("Excelente IPA")
                .build();
        review = entityManager.persist(review);
        entityManager.flush();
        entityManager.clear();

        // 4. Customer 1 ejecuta DELETE /api/v1/users/me
        String originalCust1Email = customer1.getEmail();
        setSecurityContext(customer1.getCognitoId(), originalCust1Email, "ROLE_CLIENTE");
        userService.deleteCurrentUser(originalCust1Email);
        entityManager.flush();
        entityManager.clear();

        // 5. Verificar que la reserva futura paso a CANCELLED y ahora Customer 2 puede reservar ese cupo
        Reservation cancelledRes = entityManager.find(Reservation.class, res1.getId());
        assertEquals(ReservationStatus.CANCELLED, cancelledRes.getStatus());

        setSecurityContext(customer2.getCognitoId(), customer2.getEmail(), "ROLE_CLIENTE");
        ReservationResponseDTO res2 = reservationService.createReservation(req2, customer2.getEmail());
        assertNotNull(res2.getId());
        assertEquals(ReservationStatus.PENDING, res2.getStatus());

        // 6. Verificar baja logica y anonimizacion de PII en PostgreSQL
        Customer deletedCustomer = entityManager.find(Customer.class, customer1.getId());
        assertTrue(deletedCustomer.getDeleted());
        assertNotNull(deletedCustomer.getDeletedAt());
        assertFalse(deletedCustomer.getActive());
        assertEquals("deleted_" + customer1.getId() + "@anonymized.local", deletedCustomer.getEmail());
        assertNotEquals(originalCust1Email, deletedCustomer.getEmail());
        assertEquals("Deleted User", deletedCustomer.getFullName());
        assertNull(deletedCustomer.getPhone());
        assertNull(deletedCustomer.getBirthDate());

        // 7. Verificar que Visit y Review historicas persisten intactas
        assertNotNull(entityManager.find(Visit.class, visit.getId()));
        assertNotNull(entityManager.find(Review.class, review.getId()));

        // 8. Verificar llamadas a AWS Cognito SDK v2 (globalSignOut + disableUser)
        verify(cognitoClientMock, times(1)).adminUserGlobalSignOut(any(AdminUserGlobalSignOutRequest.class));
        verify(cognitoClientMock, times(1)).adminDisableUser(any(AdminDisableUserRequest.class));

        // 9. Verificar bloqueo de JWT residual del usuario eliminado
        setSecurityContext(customer1.getCognitoId(), originalCust1Email, "ROLE_CLIENTE");
        assertThrows(AccessDeniedException.class,
                () -> userService.getProfileByEmail(originalCust1Email));
    }

    @Test
    @DisplayName("Paso 4.4: Baja de Owner bloqueada con 409 si hay reserva futura activa; exitosa en cascada tras cancelarla")
    void testOwnerDeletionBlockedByFutureReservationAndCascadesWhenClear() {
        // 1. Crear producto, menu e item en la sucursal del Owner
        Product product = Product.builder()
                .name("Scottish Ale")
                .brand(brand)
                .category(ProductCategory.BEBIDA)
                .type(ProductType.INDIVIDUAL)
                .deleted(false)
                .build();
        product = entityManager.persist(product);
        entityManager.flush();

        setSecurityContext(owner.getCognitoId(), owner.getEmail(), "ROLE_BAR");
        CreateMenuRequestDTO menuReq = CreateMenuRequestDTO.builder()
                .name("Carta Principal")
                .isActive(true)
                .startTime(LocalTime.of(0, 0))
                .endTime(LocalTime.of(23, 59))
                .build();
        MenuDTO menuDTO = menuService.createMenu(branch.getId(), menuReq);
        MenuSectionDTO secDTO = menuService.addSection(
                branch.getId(), menuDTO.getId(), new CreateMenuSectionRequestDTO("Cervezas", 1));
        MenuItemDTO itemDTO = menuService.addMenuItem(
                branch.getId(), menuDTO.getId(), secDTO.getId(),
                new CreateMenuItemRequestDTO(product.getId(), 4200.0, true, false));

        // 2. Crear reserva futura activa en la sucursal
        setSecurityContext(customer1.getCognitoId(), customer1.getEmail(), "ROLE_CLIENTE");
        ReservationRequestDTO resReq = ReservationRequestDTO.builder()
                .branchId(branch.getId())
                .partySize(3)
                .reservationDateTime(LocalDateTime.now().plusDays(2).withHour(21).withMinute(0))
                .build();
        ReservationResponseDTO res = reservationService.createReservation(resReq, customer1.getEmail());
        entityManager.flush();
        entityManager.clear();

        // 3. Owner intenta darse de baja -> 409 Conflict sin tocar DB ni llamar a Cognito
        String originalOwnerEmail = owner.getEmail();
        setSecurityContext(owner.getCognitoId(), originalOwnerEmail, "ROLE_BAR");
        assertThrows(ConflictException.class,
                () -> userService.deleteCurrentUser(originalOwnerEmail));

        verify(cognitoClientMock, never()).adminUserGlobalSignOut(any(AdminUserGlobalSignOutRequest.class));
        verify(cognitoClientMock, never()).adminDisableUser(any(AdminDisableUserRequest.class));

        Owner intactOwner = entityManager.find(Owner.class, owner.getId());
        assertFalse(intactOwner.getDeleted());
        assertEquals(originalOwnerEmail, intactOwner.getEmail());
        Branch intactBranch = entityManager.find(Branch.class, branch.getId());
        assertFalse(intactBranch.getDeleted());

        // 4. Cancelar la reserva futura
        reservationService.updateReservationStatus(res.getId(), ReservationStatus.CANCELLED, originalOwnerEmail);
        entityManager.flush();
        entityManager.clear();

        // 5. Ahora el Owner se da de baja exitosamente
        userService.deleteCurrentUser(originalOwnerEmail);
        entityManager.flush();
        entityManager.clear();

        Owner deletedOwner = entityManager.find(Owner.class, owner.getId());
        assertTrue(deletedOwner.getDeleted());
        assertNull(deletedOwner.getCuit());
        assertNull(deletedOwner.getCbu());

        Branch deletedBranch = entityManager.find(Branch.class, branch.getId());
        assertTrue(deletedBranch.getDeleted());
        assertNull(deletedBranch.getManager());

        Menu deletedMenu = entityManager.find(Menu.class, menuDTO.getId());
        assertTrue(deletedMenu.getDeleted());
        assertFalse(deletedMenu.getIsActive());

        MenuItem deactivatedItem = entityManager.find(MenuItem.class, itemDTO.getId());
        assertFalse(deactivatedItem.getActive());
        assertFalse(deactivatedItem.getAvailable());

        Product deletedProduct = entityManager.find(Product.class, product.getId());
        assertTrue(deletedProduct.getDeleted());

        verify(cognitoClientMock, times(1)).adminUserGlobalSignOut(any(AdminUserGlobalSignOutRequest.class));
        verify(cognitoClientMock, times(1)).adminDisableUser(any(AdminDisableUserRequest.class));
    }

    @Test
    @DisplayName("Paso 4.5: Baja de Manager lo desasigna de sus sucursales, anonimiza PII y revoca en Cognito")
    void testManagerDeletionUnassignsFromBranchesAndRevokesInCognito() {
        Branch beforeBranch = entityManager.find(Branch.class, branch.getId());
        assertNotNull(beforeBranch.getManager());
        assertEquals(manager.getId(), beforeBranch.getManager().getId());

        String originalManagerEmail = manager.getEmail();
        setSecurityContext(manager.getCognitoId(), originalManagerEmail, "ROLE_ENCARGADO");

        userService.deleteCurrentUser(originalManagerEmail);
        entityManager.flush();
        entityManager.clear();

        Branch afterBranch = entityManager.find(Branch.class, branch.getId());
        assertNull(afterBranch.getManager(), "La sucursal debe quedar sin encargado asignado");
        assertFalse(afterBranch.getDeleted(), "La sucursal sigue activa");

        Manager deletedManager = entityManager.find(Manager.class, manager.getId());
        assertTrue(deletedManager.getDeleted());
        assertNull(deletedManager.getCuil());
        assertNull(deletedManager.getContactPhone());
        assertEquals("deleted_" + manager.getId() + "@anonymized.local", deletedManager.getEmail());

        verify(cognitoClientMock, times(1)).adminUserGlobalSignOut(any(AdminUserGlobalSignOutRequest.class));
        verify(cognitoClientMock, times(1)).adminDisableUser(any(AdminDisableUserRequest.class));
    }

    @Test
    @DisplayName("Paso 4.6: Rollback ante fallo de Cognito revierte cambios en PostgreSQL y mantiene al usuario intacto")
    void testRollbackWhenCognitoFailsLeavesUserAndReservationsIntact() {
        LocalDateTime futureSlot = LocalDateTime.now().plusDays(4).withHour(20).withMinute(0);
        setSecurityContext(customer1.getCognitoId(), customer1.getEmail(), "ROLE_CLIENTE");

        ReservationRequestDTO req = ReservationRequestDTO.builder()
                .branchId(branch.getId())
                .partySize(2)
                .reservationDateTime(futureSlot)
                .build();
        ReservationResponseDTO res = reservationService.createReservation(req, customer1.getEmail());
        entityManager.flush();
        entityManager.clear();

        // Configurar fallo en Cognito al ejecutar adminDisableUser
        CognitoIdentityProviderException cognitoError = (CognitoIdentityProviderException) CognitoIdentityProviderException.builder()
                .awsErrorDetails(AwsErrorDetails.builder().errorMessage("Cognito Service Unavailable").build())
                .build();
        doThrow(cognitoError).when(cognitoClientMock).adminDisableUser(any(AdminDisableUserRequest.class));

        String originalEmail = customer1.getEmail();
        assertThrows(RuntimeException.class,
                () -> userService.deleteCurrentUser(originalEmail));

        // Limpiar el contexto L1 tras el fallo antes del commit para verificar el estado persistido en DB
        entityManager.clear();

        Customer intactCustomer = entityManager.find(Customer.class, customer1.getId());
        assertNotNull(intactCustomer);
        assertFalse(intactCustomer.getDeleted(), "El usuario no debe quedar eliminado en DB si Cognito falla");
        assertTrue(intactCustomer.getActive());
        assertEquals(originalEmail, intactCustomer.getEmail(), "El email original debe permanecer intacto");
        assertEquals("Juan Customer", intactCustomer.getFullName());

        Reservation intactReservation = entityManager.find(Reservation.class, res.getId());
        assertEquals(ReservationStatus.PENDING, intactReservation.getStatus(),
                "La reserva futura no debe quedar cancelada en DB si la transaccion fallo");
    }
}
