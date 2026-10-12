package com.tallerwebi.visit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VisitControllerTest {

    @Mock
    private VisitService visitServiceMock;

    @Mock
    private Jwt jwtMock;

    @InjectMocks
    private VisitController visitController;

    @Test
    public void testRecordVisit() {
        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(visitServiceMock.recordVisit(any(), eq("cust@test.com"))).thenReturn(new Visit());

        ResponseEntity<Visit> res = visitController.recordVisit(jwtMock, new Visit());
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    public void testGetVisits() {
        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(visitServiceMock.getCustomerVisits("cust@test.com")).thenReturn(List.of(new Visit()));

        ResponseEntity<List<Visit>> res = visitController.getVisits(jwtMock);
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(1, res.getBody().size());
    }
}
