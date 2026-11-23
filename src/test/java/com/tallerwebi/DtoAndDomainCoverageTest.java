package com.tallerwebi;

import com.tallerwebi.auth.dto.*;
import com.tallerwebi.branch.BranchAddress;
import com.tallerwebi.branch.MenuItem;
import com.tallerwebi.branch.dto.*;
import com.tallerwebi.brand.BrandSubscription;
import com.tallerwebi.brand.SubscriptionStatus;
import com.tallerwebi.brand.dto.BrandRequestDTO;
import com.tallerwebi.brand.dto.BrandResponseDTO;
import com.tallerwebi.loyalty.Redemption;
import com.tallerwebi.loyalty.Reward;
import com.tallerwebi.product.ProductCategory;
import com.tallerwebi.product.ProductType;
import com.tallerwebi.product.dto.ProductRequestDTO;
import com.tallerwebi.product.dto.ProductResponseDTO;
import com.tallerwebi.reservation.Reservation;
import com.tallerwebi.reservation.ReservationStatus;
import com.tallerwebi.shared.Address;
import com.tallerwebi.shared.Schedule;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.UserRole;
import com.tallerwebi.user.dto.UpdateProfileRequestDTO;
import com.tallerwebi.user.dto.UserResponseDTO;
import com.tallerwebi.visit.Review;
import com.tallerwebi.visit.Visit;
import com.tallerwebi.visit.VisitOrigin;
import com.tallerwebi.visit.VisitStatus;
import org.junit.jupiter.api.Test;

import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class DtoAndDomainCoverageTest {

    @Test
    public void testAuthDTOs() {
        AccountConfirmationRequestDTO ac = new AccountConfirmationRequestDTO();
        ac.setEmail("a@b.com");
        ac.setCode("123");
        assertEquals("a@b.com", ac.getEmail());
        assertEquals("123", ac.getCode());

        ChangePasswordRequestDTO cp = new ChangePasswordRequestDTO();
        cp.setCurrentPassword("old");
        cp.setNewPassword("new");
        assertEquals("old", cp.getCurrentPassword());
        assertEquals("new", cp.getNewPassword());

        ForgotPasswordRequestDTO fp = new ForgotPasswordRequestDTO();
        fp.setEmail("a@b.com");
        assertEquals("a@b.com", fp.getEmail());

        LoginRequestDTO lr = new LoginRequestDTO();
        lr.setEmail("a@b.com");
        lr.setPassword("pass");
        assertEquals("a@b.com", lr.getEmail());
        assertEquals("pass", lr.getPassword());

        LoginResponseDTO lres = new LoginResponseDTO();
        lres.setAccessToken("acc");
        lres.setIdToken("id");
        lres.setRefreshToken("ref");
        lres.setExpiresIn(3600);
        lres.setTokenType("Bearer");
        UserResponseDTO userRes = new UserResponseDTO();
        lres.setUser(userRes);

        assertEquals("acc", lres.getAccessToken());
        assertEquals("id", lres.getIdToken());
        assertEquals("ref", lres.getRefreshToken());
        assertEquals(3600, lres.getExpiresIn());
        assertEquals("Bearer", lres.getTokenType());
        assertEquals(userRes, lres.getUser());

        LogoutRequestDTO logoutReq = new LogoutRequestDTO();
        logoutReq.setAccessToken("token123");
        assertEquals("token123", logoutReq.getAccessToken());
        LogoutRequestDTO lrFull = new LogoutRequestDTO("token456");
        assertEquals("token456", lrFull.getAccessToken());
        ResendCodeRequestDTO rc = new ResendCodeRequestDTO();
        rc.setEmail("a@b.com");
        assertEquals("a@b.com", rc.getEmail());

        ResetPasswordRequestDTO rp = new ResetPasswordRequestDTO();
        rp.setEmail("a@b.com");
        rp.setCode("123456");
        rp.setNewPassword("newPass");
        assertEquals("a@b.com", rp.getEmail());
        assertEquals("123456", rp.getCode());
        assertEquals("newPass", rp.getNewPassword());

        ResetPasswordRequestDTO rpFull = new ResetPasswordRequestDTO("a@b.com", "123456", "newPass");
        assertEquals("a@b.com", rpFull.getEmail());
        assertEquals("123456", rpFull.getCode());
        assertEquals("newPass", rpFull.getNewPassword());

        UserRegistrationRequestDTO ur = new UserRegistrationRequestDTO();
        ur.setEmail("a@b.com");
        ur.setPassword("pass");
        ur.setName("Name");
        ur.setPhone("123");
        ur.setUsername("user");
        ur.setCuit("20-12345678-9");
        ur.setCompanyName("Comp");
        ur.setTaxStatus("RI");
        ur.setCbu("000");
        ur.setIdFrontUrl("f.jpg");
        ur.setIdBackUrl("b.jpg");
        ur.setBylawsUrl("b.pdf");
        ur.setCuil("20-87654321-9");
        ur.setContactPhone("1234");
        ur.setBirthDate("1995-01-01");

        assertEquals("a@b.com", ur.getEmail());
        assertEquals("pass", ur.getPassword());
        assertEquals("Name", ur.getName());
        assertEquals("123", ur.getPhone());
        assertEquals("user", ur.getUsername());
        assertEquals("20-12345678-9", ur.getCuit());
        assertEquals("Comp", ur.getCompanyName());
        assertEquals("RI", ur.getTaxStatus());
        assertEquals("000", ur.getCbu());
        assertEquals("f.jpg", ur.getIdFrontUrl());
        assertEquals("b.jpg", ur.getIdBackUrl());
        assertEquals("b.pdf", ur.getBylawsUrl());
        assertEquals("20-87654321-9", ur.getCuil());
        assertEquals("1234", ur.getContactPhone());
        assertEquals("1995-01-01", ur.getBirthDate());
    }

    @Test
    public void testBranchDTOs() {
        BranchRequestDTO br = new BranchRequestDTO();
        br.setName("Name");
        br.setNombre("Name");
        br.setCapacity(100L);
        br.setCapacidad(100L);
        br.setAcceptsReservations(true);
        br.setAceptaReservas(true);
        br.setReservationToleranceMinutes(15);
        br.setToleranciaReservaMinutos(15);
        br.setVibeTags(List.of("tag"));
        br.setAddressText("addr");
        br.setDireccionTexto("addr");
        br.setLocality("loc");
        br.setLocalidad("loc");
        br.setLatitude(1.0);
        br.setLatitud(1.0);
        br.setLongitude(2.0);
        br.setLongitud(2.0);

        assertEquals("Name", br.getName());
        assertEquals("Name", br.getNombre());
        assertEquals(100L, br.getCapacity());
        assertEquals(100L, br.getCapacidad());
        assertTrue(br.getAcceptsReservations());
        assertTrue(br.getAceptaReservas());
        assertEquals(15, br.getReservationToleranceMinutes());
        assertEquals(15, br.getToleranciaReservaMinutos());
        assertEquals(1, br.getVibeTags().size());
        assertEquals("addr", br.getAddressText());
        assertEquals("addr", br.getDireccionTexto());
        assertEquals("loc", br.getLocality());
        assertEquals("loc", br.getLocalidad());
        assertEquals(1.0, br.getLatitude());
        assertEquals(1.0, br.getLatitud());
        assertEquals(2.0, br.getLongitude());
        assertEquals(2.0, br.getLongitud());

        BranchResponseDTO bres = new BranchResponseDTO();
        UUID id = UUID.randomUUID();
        bres.setId(id);
        bres.setName("Name");
        bres.setCapacity(100L);
        bres.setAcceptsReservations(true);
        bres.setReservationToleranceMinutes(15);
        bres.setQrToken("qr123");
        bres.setVibeTags(List.of("tag"));
        bres.setBrandId(id);
        bres.setBrandName("Brand");
        bres.setManagerEmail("mgr@bar.com");
        bres.setAddressText("addr");
        bres.setLocality("loc");
        bres.setLatitude(1.0);
        bres.setLongitude(2.0);

        assertEquals(id, bres.getId());
        assertEquals("Name", bres.getName());
        assertEquals(100L, bres.getCapacity());
        assertTrue(bres.getAcceptsReservations());
        assertEquals(15, bres.getReservationToleranceMinutes());
        assertEquals("qr123", bres.getQrToken());
        assertEquals(id, bres.getBrandId());
        assertEquals("Brand", bres.getBrandName());
        assertEquals("addr", bres.getAddressText());
        assertEquals("loc", bres.getLocality());
        assertEquals("mgr@bar.com", bres.getManagerEmail());
        assertEquals(1.0, bres.getLatitude());
        assertEquals(2.0, bres.getLongitude());
        bres.setQrToken("QR-123");
        assertEquals("QR-123", bres.getQrToken());

        MenuItemResponseDTO mir = new MenuItemResponseDTO();
        mir.setId(id);
        mir.setProductId(id);
        mir.setItemId(id);
        mir.setName("IPA");
        mir.setNombre("IPA");
        mir.setDescription("Desc");
        mir.setImageUrl("img.png");
        mir.setCategory(ProductCategory.DRINK);
        mir.setClasificacionItem(ProductCategory.DRINK);
        mir.setType(ProductType.INDIVIDUAL);
        mir.setTipoItem(ProductType.INDIVIDUAL);
        mir.setPrice(5.0);
        mir.setPrecio(5.0);
        mir.setAvailable(true);
        mir.setDisponibilidad(true);
        mir.setActive(true);
        mir.setActivo(true);
        mir.setOutOfStock(false);
        mir.setAgotado(false);
        mir.setAverageRating(4.5);

        assertEquals(id, mir.getId());
        assertEquals(id, mir.getProductId());
        assertEquals(id, mir.getItemId());
        assertEquals("IPA", mir.getName());
        assertEquals("IPA", mir.getNombre());
        assertEquals("Desc", mir.getDescription());
        assertEquals("img.png", mir.getImageUrl());
        assertEquals(ProductCategory.DRINK, mir.getCategory());
        assertEquals(ProductCategory.DRINK, mir.getClasificacionItem());
        assertEquals(ProductType.INDIVIDUAL, mir.getType());
        assertEquals(ProductType.INDIVIDUAL, mir.getTipoItem());
        assertEquals(5.0, mir.getPrice());
        assertEquals(5.0, mir.getPrecio());
        assertTrue(mir.getAvailable());
        assertTrue(mir.getDisponibilidad());
        assertTrue(mir.getActive());
        assertTrue(mir.getActivo());
        assertFalse(mir.getOutOfStock());
        assertFalse(mir.getAgotado());
        assertEquals(4.5, mir.getAverageRating());
    }

    @Test
    public void testBrandAndProductDTOs() {
        BrandRequestDTO br = new BrandRequestDTO();
        br.setName("Brand");
        assertEquals("Brand", br.getName());

        BrandResponseDTO bres = new BrandResponseDTO();
        UUID id = UUID.randomUUID();
        bres.setId(id);
        bres.setName("Brand");
        bres.setNombre("Brand");
        bres.setOwnerEmail("owner@bar.com");
        bres.setDuenoEmail("owner@bar.com");
        assertEquals(id, bres.getId());
        assertEquals("Brand", bres.getName());
        assertEquals("Brand", bres.getNombre());
        assertEquals("owner@bar.com", bres.getOwnerEmail());
        assertEquals("owner@bar.com", bres.getDuenoEmail());

        ProductRequestDTO pr = new ProductRequestDTO();
        pr.setName("P");
        pr.setNombre("P");
        pr.setDescription("D");
        pr.setDescripcion("D");
        pr.setImageUrl("I");
        pr.setUrlImagen("I");
        pr.setCategory(ProductCategory.FOOD);
        pr.setClasificacionItem(ProductCategory.FOOD);
        pr.setType(ProductType.COMBO);
        pr.setTipoItem(ProductType.COMBO);
        assertEquals("P", pr.getName());
        assertEquals("P", pr.getNombre());
        assertEquals("D", pr.getDescription());
        assertEquals("D", pr.getDescripcion());
        assertEquals("I", pr.getImageUrl());
        assertEquals("I", pr.getUrlImagen());
        assertEquals(ProductCategory.FOOD, pr.getCategory());
        assertEquals(ProductCategory.FOOD, pr.getClasificacionItem());
        assertEquals(ProductType.COMBO, pr.getType());
        assertEquals(ProductType.COMBO, pr.getTipoItem());

        ProductResponseDTO pres = new ProductResponseDTO();
        pres.setId(id);
        pres.setName("P");
        pres.setNombre("P");
        pres.setDescription("D");
        pres.setDescripcion("D");
        pres.setImageUrl("I");
        pres.setUrlImagen("I");
        pres.setCategory(ProductCategory.FOOD);
        pres.setClasificacionItem(ProductCategory.FOOD);
        pres.setType(ProductType.COMBO);
        pres.setTipoItem(ProductType.COMBO);
        assertEquals(id, pres.getId());
        assertEquals("P", pres.getName());
        assertEquals("P", pres.getNombre());
        assertEquals("D", pres.getDescription());
        assertEquals("D", pres.getDescripcion());
        assertEquals("I", pres.getImageUrl());
        assertEquals("I", pres.getUrlImagen());
        assertEquals(ProductCategory.FOOD, pres.getCategory());
        assertEquals(ProductCategory.FOOD, pres.getClasificacionItem());
        assertEquals(ProductType.COMBO, pres.getType());
        assertEquals(ProductType.COMBO, pres.getTipoItem());
    }

    @Test
    public void testUserDTOs() {
        UpdateProfileRequestDTO up = new UpdateProfileRequestDTO();
        up.setName("N");
        up.setUsername("U");
        up.setBirthDate("2000-01-01");
        up.setPhone("123");
        up.setProfilePictureUrl("photo");
        assertEquals("N", up.getName());
        assertEquals("U", up.getUsername());
        assertEquals("2000-01-01", up.getBirthDate());
        assertEquals("123", up.getPhone());
        assertEquals("photo", up.getProfilePictureUrl());

        UserResponseDTO ur = new UserResponseDTO();
        UUID id = UUID.randomUUID();
        ur.setId(id);
        ur.setName("N");
        ur.setEmail("e@e.com");
        ur.setPhone("123");
        ur.setRole(UserRole.CUSTOMER);
        ur.setUsername("U");
        ur.setBirthDate("2000-01-01");
        ur.setProfilePictureUrl("photo");
        ur.setCuit("20");
        ur.setCompanyName("C");
        ur.setTaxStatus("RI");
        ur.setCbu("000");
        ur.setCuil("20");

        assertEquals(id, ur.getId());
        assertEquals("N", ur.getName());
        assertEquals("e@e.com", ur.getEmail());
        assertEquals(UserRole.CUSTOMER, ur.getRole());
    }

    @Test
    public void testDomainEntitiesAndEnums() {
        UUID id = UUID.randomUUID();
        Customer customer = new Customer();
        customer.setId(id);

        Address addr = new Address();
        addr.setId(id);
        addr.setAddressText("St 1");
        addr.setLocality("Loc");
        addr.setLatitude(1.0);
        addr.setLongitude(2.0);
        assertEquals(id, addr.getId());

        BranchAddress ba = new BranchAddress();
        ba.setId(id);
        assertEquals(id, ba.getId());

        MenuItem item = new MenuItem();
        item.setId(id);
        item.setPrice(10.0);
        item.setAvailable(true);
        item.setActive(true);
        item.setOutOfStock(false);
        item.setAverageRating(4.5);
        assertEquals(id, item.getId());
        assertEquals(10.0, item.getPrice());

        BrandSubscription bs = new BrandSubscription();
        bs.setId(id);
        bs.setStatus(SubscriptionStatus.ACTIVE);
        bs.setStartDate(LocalDate.now());

        assertEquals(SubscriptionStatus.ACTIVE, bs.getStatus());
        assertEquals(SubscriptionStatus.EXPIRED, SubscriptionStatus.valueOf("EXPIRED"));

        Reward rw = new Reward();
        rw.setId(id);
        rw.setName("Free Drink");

        Redemption r = new Redemption();
        r.setId(id);
        r.setReward(rw);

        assertEquals(id, r.getId());

        Schedule sc = new Schedule();
        sc.setId(id);
        sc.setOpeningTime(Time.valueOf("18:00:00"));
        sc.setClosingTime(Time.valueOf("02:00:00"));
        assertEquals(id, sc.getId());

        Visit v = new Visit();
        v.setId(id);
        v.setOrigin(VisitOrigin.WALK_IN);
        v.setStatus(VisitStatus.ACTIVE);
        assertEquals(VisitOrigin.WALK_IN, v.getOrigin());
        assertEquals(VisitStatus.ACTIVE, v.getStatus());

        Reservation res = new Reservation();
        res.setId(id);
        res.setPartySize(4);
        res.setStatus(ReservationStatus.CONFIRMED);
        assertEquals(4, res.getPartySize());
        assertEquals(ReservationStatus.CONFIRMED, res.getStatus());

        Review rev = new Review();
        rev.setId(id);
        rev.setRating(5);
        rev.setComment("Great!");
        rev.setPhotoUrl("http://photo.com/1.jpg");
        rev.setCreatedAt(LocalDateTime.now());
        assertEquals(5, rev.getRating());
        assertEquals("Great!", rev.getComment());
        assertEquals("http://photo.com/1.jpg", rev.getPhotoUrl());
        assertNotNull(rev.getCreatedAt());

        com.tallerwebi.visit.dto.CreateReviewRequestDTO crr = new com.tallerwebi.visit.dto.CreateReviewRequestDTO();
        crr.setVisitId(id);
        crr.setMenuItemId(id);
        crr.setRating(5);
        crr.setComment("Delicious");
        crr.setPhotoUrl("url");
        assertEquals(id, crr.getVisitId());
        assertEquals(id, crr.getMenuItemId());
        assertEquals(5, crr.getRating());
        assertEquals("Delicious", crr.getComment());
        assertEquals("url", crr.getPhotoUrl());

        com.tallerwebi.visit.dto.ReviewResponseDTO rres = new com.tallerwebi.visit.dto.ReviewResponseDTO();
        rres.setId(id);
        rres.setVisitId(id);
        rres.setMenuItemId(id);
        rres.setMenuItemName("Negroni");
        rres.setBranchId(id);
        rres.setBranchName("Palermo");
        rres.setRating(5);
        rres.setComment("Nice");
        rres.setPhotoUrl("url");
        rres.setCreatedAt(LocalDateTime.now());
        assertEquals(id, rres.getId());
        assertEquals("Negroni", rres.getMenuItemName());
        assertEquals("Palermo", rres.getBranchName());

        com.tallerwebi.visit.dto.ScanQrRequestDTO scanReq = new com.tallerwebi.visit.dto.ScanQrRequestDTO("QR-123");
        assertEquals("QR-123", scanReq.getQrData());
        scanReq.setQrData("QR-456");
        assertEquals("QR-456", scanReq.getQrData());

        com.tallerwebi.visit.dto.QrCheckInResponseDTO checkInRes = com.tallerwebi.visit.dto.QrCheckInResponseDTO.builder()
                .visitId(id)
                .branchId(id)
                .branchName("Branch")
                .origin(com.tallerwebi.visit.VisitOrigin.WALK_IN)
                .status(com.tallerwebi.visit.VisitStatus.ACTIVE)
                .reservationId(id)
                .visitDate(LocalDateTime.now())
                .alreadyCheckedIn(true)
                .build();
        assertEquals(id, checkInRes.getVisitId());
        assertEquals(id, checkInRes.getBranchId());
        assertEquals("Branch", checkInRes.getBranchName());
        assertEquals(com.tallerwebi.visit.VisitOrigin.WALK_IN, checkInRes.getOrigin());
        assertEquals(com.tallerwebi.visit.VisitStatus.ACTIVE, checkInRes.getStatus());
        assertEquals(id, checkInRes.getReservationId());
        assertTrue(checkInRes.isAlreadyCheckedIn());

        com.tallerwebi.reservation.dto.UpdateReservationStatusRequestDTO updateReq =
                new com.tallerwebi.reservation.dto.UpdateReservationStatusRequestDTO("CONFIRMED");
        assertEquals("CONFIRMED", updateReq.getStatus());
        assertEquals(com.tallerwebi.reservation.ReservationStatus.CONFIRMED, updateReq.parseStatus());

        com.tallerwebi.reservation.dto.ReservationResponseDTO resResponse =
                com.tallerwebi.reservation.dto.ReservationResponseDTO.builder()
                        .id(id)
                        .branchId(id)
                        .branchName("Branch")
                        .customerId(id)
                        .customerName("Customer")
                        .partySize(4)
                        .reservationDateTime(LocalDateTime.now())
                        .status(com.tallerwebi.reservation.ReservationStatus.CONFIRMED)
                        .build();
        assertEquals(id, resResponse.getId());
        assertEquals(4, resResponse.getGuestCount());
        assertNotNull(resResponse.getReservationDate());

        // Fase 3: Batch Review DTOs
        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO itemReviewDTO =
                new com.tallerwebi.visit.dto.CreateMenuItemReviewDTO(id, 5, "Genial", "http://photo.com");
        assertEquals(id, itemReviewDTO.getMenuItemId());
        assertEquals(5, itemReviewDTO.getRating());
        assertEquals("Genial", itemReviewDTO.getComment());
        assertEquals("http://photo.com", itemReviewDTO.getPhotoUrl());

        com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO batchRequestDTO =
                new com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO(id, List.of(itemReviewDTO));
        assertEquals(id, batchRequestDTO.getVisitId());
        assertEquals(1, batchRequestDTO.getReviews().size());

        com.tallerwebi.visit.dto.ReviewBatchResponseDTO batchResponseDTO =
                new com.tallerwebi.visit.dto.ReviewBatchResponseDTO(id, 1, List.of());
        assertEquals(id, batchResponseDTO.getVisitId());
        assertEquals(1, batchResponseDTO.getCreatedCount());
        assertTrue(batchResponseDTO.getReviews().isEmpty());
    }

    @Test
    public void testMenuAndManagerDTOs() {
        UUID id = UUID.randomUUID();
        CreateMenuItemRequestDTO cmi = new CreateMenuItemRequestDTO();
        cmi.setProductId(id);
        cmi.setPrice(100.0);
        cmi.setIsAvailable(true);
        cmi.setAvailable(true);
        cmi.setIsOutOfStock(false);
        cmi.setOutOfStock(false);
        assertEquals(id, cmi.getProductId());
        assertEquals(100.0, cmi.getPrice());
        assertTrue(cmi.getIsAvailable());
        assertTrue(cmi.getAvailable());
        assertFalse(cmi.getIsOutOfStock());
        assertFalse(cmi.getOutOfStock());

        CreateMenuItemRequestDTO cmiAll = new CreateMenuItemRequestDTO(id, 100.0, true, false);
        assertEquals(id, cmiAll.getProductId());

        UpdateMenuItemRequestDTO umi = new UpdateMenuItemRequestDTO();
        umi.setPrice(200.0);
        umi.setIsAvailable(false);
        umi.setAvailable(false);
        umi.setIsOutOfStock(true);
        umi.setOutOfStock(true);
        assertEquals(200.0, umi.getPrice());
        assertFalse(umi.getIsAvailable());
        assertFalse(umi.getAvailable());
        assertTrue(umi.getIsOutOfStock());
        assertTrue(umi.getOutOfStock());

        UpdateMenuItemRequestDTO umiAll = new UpdateMenuItemRequestDTO(200.0, false, true);
        assertEquals(200.0, umiAll.getPrice());

        UpdateStockRequestDTO us = new UpdateStockRequestDTO();
        us.setOutOfStock(true);
        assertTrue(us.getOutOfStock());
        UpdateStockRequestDTO usAll = new UpdateStockRequestDTO(false);
        assertFalse(usAll.getOutOfStock());

        UpdateMenuRequestDTO um = new UpdateMenuRequestDTO();
        um.setName("Menu");
        um.setIsActive(true);
        um.setStartTime(LocalTime.of(10, 0));
        um.setEndTime(LocalTime.of(22, 0));
        assertEquals("Menu", um.getName());
        assertTrue(um.getIsActive());
        assertEquals(LocalTime.of(10, 0), um.getStartTime());
        assertEquals(LocalTime.of(22, 0), um.getEndTime());

        UpdateMenuRequestDTO umAll = new UpdateMenuRequestDTO("Menu", true, LocalTime.of(10, 0), LocalTime.of(22, 0));
        assertEquals("Menu", umAll.getName());

        UpdateMenuSectionRequestDTO ums = new UpdateMenuSectionRequestDTO();
        ums.setName("Section");
        ums.setOrderIndex(1);
        assertEquals("Section", ums.getName());
        assertEquals(1, ums.getOrderIndex());

        UpdateMenuSectionRequestDTO umsAll = new UpdateMenuSectionRequestDTO("Section", 1);
        assertEquals("Section", umsAll.getName());

        AssignManagerRequestDTO am = new AssignManagerRequestDTO();
        am.setManagerEmail("mgr@bar.com");
        assertEquals("mgr@bar.com", am.getManagerEmail());

        AssignManagerRequestDTO amAll = new AssignManagerRequestDTO("mgr@bar.com");
        assertEquals("mgr@bar.com", amAll.getManagerEmail());

        com.tallerwebi.shared.exception.ConflictException ce = new com.tallerwebi.shared.exception.ConflictException("conflict");
        assertEquals("conflict", ce.getMessage());
    }
}


