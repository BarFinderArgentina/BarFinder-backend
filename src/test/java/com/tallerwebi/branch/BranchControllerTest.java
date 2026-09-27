package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BranchControllerTest {

    @Mock
    private BranchService branchServiceMock;

    @Mock
    private Jwt jwtMock;

    @InjectMocks
    private BranchController branchController;

    @Test
    public void testCreateBranch() {
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        BranchResponseDTO res = new BranchResponseDTO();
        when(branchServiceMock.createBranch(any(), eq("owner@bar.com"))).thenReturn(res);

        ResponseEntity<BranchResponseDTO> response = branchController.createBranch(jwtMock, new BranchRequestDTO());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetBranches() {
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        when(branchServiceMock.getBranches("owner@bar.com")).thenReturn(List.of(new BranchResponseDTO()));

        ResponseEntity<List<BranchResponseDTO>> response = branchController.getBranches(jwtMock);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    public void testEditBranch() {
        UUID id = UUID.randomUUID();
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        when(branchServiceMock.editBranch(eq(id), any(), eq("owner@bar.com"))).thenReturn(new BranchResponseDTO());

        ResponseEntity<BranchResponseDTO> response = branchController.editBranch(jwtMock, id, new BranchRequestDTO());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetMenu() {
        UUID id = UUID.randomUUID();
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        when(branchServiceMock.getMenuForEditing(id, "owner@bar.com")).thenReturn(List.of(new MenuItemResponseDTO()));

        ResponseEntity<List<MenuItemResponseDTO>> response = branchController.getMenu(jwtMock, id);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testSearchProducts() {
        when(branchServiceMock.searchByProductOrderedByRating("IPA")).thenReturn(List.of(new ItemSearchResultDTO()));

        ResponseEntity<List<ItemSearchResultDTO>> response = branchController.searchProducts("IPA", null);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }
}
